package pl.shopflow.product;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.shopflow.admin.dto.AdminProductSummaryResponse;
import pl.shopflow.admin.dto.AdminProductFilter;
import pl.shopflow.admin.dto.AdminProductVariantResponse;
import pl.shopflow.category.CategoryEntity;
import pl.shopflow.category.CategoryRepository;
import pl.shopflow.common.BusinessException;
import pl.shopflow.common.ErrorCode;
import pl.shopflow.common.PageResponse;
import pl.shopflow.config.ShopflowProperties;
import pl.shopflow.product.dto.*;
import pl.shopflow.utils.SlugUtils;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductVariantMapper productVariantMapper;
    private final ProductMapper mapper;
    private final ShopflowProperties properties;

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> getAll(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable, ProductStatus.ACTIVE).map(mapper::toSummary));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminProductSummaryResponse> getAllForAdmin(Pageable pageable, AdminProductFilter filter) {
        Specification<ProductEntity> specification =
                Specification.allOf(ProductSpecification.hasStatus(filter.status()),
                        ProductSpecification.nameOrSkuContains(filter.search()),
                        ProductSpecification.inCategory(filter.categoryId()),
                        ProductSpecification.lowStock(filter.lowStock(), properties.lowStockThreshold())
                );

        return PageResponse.from(repository.findAll(specification, pageable)
                .map(product -> mapper.toAdminSummary(product, properties.lowStockThreshold())));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(String slug) {
        ProductEntity product = repository.findBySlugAndStatus(slug, ProductStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        return mapper.toResponse(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String trimmedDescription = null;

        if (request.description() != null) {
            trimmedDescription = request.description().strip();
        }

        String trimmedBrand = request.brand().strip();
        String slug = SlugUtils.toSlug(normalizeName(request.name()));

        CategoryEntity category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_DOES_NOT_EXIST, "Category not found"));

        boolean exists = repository.existsBySlug(slug);

        if (exists) {
            throw new BusinessException(ErrorCode.PRODUCT_EXISTS, "Product with this name already exists");
        }

        ProductEntity product = mapper.toEntity(request);

        product.setName(normalizeName(request.name()));
        product.setDescription(trimmedDescription);
        product.setBrand(trimmedBrand);
        product.setCategory(category);
        product.setSlug(slug);

        repository.save(product);

        return mapper.toResponse(product);
    }

    @Transactional
    public ProductResponse update(UUID id, ProductRequest request) {
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        CategoryEntity category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_DOES_NOT_EXIST, "Category not found"));

        String trimmedDescription = null;

        if (request.description() != null) {
            trimmedDescription = request.description().strip();
        }

        String trimmedBrand = request.brand().strip();
        String slug = SlugUtils.toSlug(normalizeName(request.name()));

        boolean exists = repository.existsBySlugAndIdNot(slug, id);

        if (exists) {
            throw new BusinessException(ErrorCode.PRODUCT_EXISTS, "Product with this name already exists");
        }

        mapper.updateEntity(request, product);

        product.setName(normalizeName(request.name()));
        product.setDescription(trimmedDescription);
        product.setBrand(trimmedBrand);
        product.setSlug(slug);
        product.setCategory(category);

        repository.flush();

        return mapper.toResponse(product);
    }

    @Transactional
    public void delete(UUID id) {
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        if (product.getStatus() != ProductStatus.DRAFT) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_DELETABLE,
                    "Only draft products can be deleted. Archive the product instead.");
        }

        repository.delete(product);
    }

    @Transactional
    public ProductResponse draft(UUID id) {
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        product.changeStatus(ProductStatus.DRAFT);

        repository.flush();

        return mapper.toResponse(product);
    }

    @Transactional
    public ProductResponse publish(UUID id) {
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        product.changeStatus(ProductStatus.ACTIVE);

        repository.flush();

        return mapper.toResponse(product);
    }

    @Transactional
    public ProductResponse archive(UUID id) {
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        product.changeStatus(ProductStatus.ARCHIVED);

        repository.flush();

        return mapper.toResponse(product);
    }

    @Transactional
    public AdminProductVariantResponse createVariant(UUID productId, ProductVariantRequest request) {
        if (request.compareAtPrice() != null && request.price().compareTo(request.compareAtPrice()) >= 0) {
            throw new BusinessException(ErrorCode.INVALID_COMPARE_AT_PRICE,
                    "Compare-at price must be greater than price");
        }

        ProductEntity product = repository.findById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_DOES_NOT_EXIST, "Product not found"));

        String sku = normalizeSku(request.sku());

        boolean exists = productVariantRepository.existsBySku(sku);

        if (exists) {
            throw new BusinessException(ErrorCode.PRODUCT_VARIANT_EXISTS,
                    "Variant with SKU " + sku + " already exists");
        }

        ProductVariantEntity variant = productVariantMapper.toEntity(request);

        variant.setName(request.name().strip());
        variant.setSku(sku);
        variant.setProduct(product);

        productVariantRepository.save(variant);

        return productVariantMapper.toAdminResponse(variant);
    }

    @Transactional
    public AdminProductVariantResponse updateVariant(UUID productId, UUID id, ProductVariantRequest request) {
        if (request.compareAtPrice() != null && request.price().compareTo(request.compareAtPrice()) >= 0) {
            throw new BusinessException(ErrorCode.INVALID_COMPARE_AT_PRICE,
                    "Compare-at price must be greater than price");
        }

        ProductVariantEntity variant = productVariantRepository.findById(id).orElseThrow(
                () -> new BusinessException(ErrorCode.PRODUCT_VARIANT_DOES_NOT_EXIST, "Variant not found")
        );

        if (!variant.getProduct().getId().equals(productId)) {
            throw new BusinessException(ErrorCode.PRODUCT_VARIANT_DOES_NOT_EXIST, "Variant not found");
        }

        if (request.stockQuantity() < variant.getReservedQuantity()) {
            throw new BusinessException(ErrorCode.STOCK_BELOW_RESERVED,
                    "Stock quantity cannot be lower than reserved quantity (" + variant.getReservedQuantity() + ")");
        }

        String sku = normalizeSku(request.sku());

        if (productVariantRepository.existsBySkuAndIdNot(sku, id)) {
            throw new BusinessException(ErrorCode.PRODUCT_VARIANT_EXISTS,
                    "Variant with SKU " + sku + " already exists");
        }

        productVariantMapper.updateProductVariant(request, variant);

        variant.setSku(sku);
        variant.setName(normalizeName(request.name()));

        productVariantRepository.flush();

        return productVariantMapper.toAdminResponse(variant);
    }

    private String normalizeSku(String sku) {
        return sku.strip().toUpperCase(Locale.ROOT);
    }

    private String normalizeName(String name) {
        return name.strip();
    }
}
