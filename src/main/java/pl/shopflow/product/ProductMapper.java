package pl.shopflow.product;

import org.mapstruct.*;
import pl.shopflow.admin.dto.AdminProductSummaryResponse;
import pl.shopflow.product.dto.ProductRequest;
import pl.shopflow.product.dto.ProductResponse;
import pl.shopflow.product.dto.ProductSummaryResponse;

import java.math.BigDecimal;
import java.util.Comparator;

@Mapper(componentModel = "spring", uses = ProductVariantMapper.class, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductMapper {

    @Mapping(target = "variants", source = "variants", qualifiedByName = "activeVariants")
    ProductResponse toResponse(ProductEntity product);

    @Mapping(target = "minPrice", expression = "java(minPrice(product))")
    @Mapping(target = "maxPrice", expression = "java(maxPrice(product))")
    @Mapping(target = "stock", expression = "java(stock(product))")
    @Mapping(target = "variantsCount", expression = "java(variantsCount(product))")
    @Mapping(target = "imageUrl", expression = "java(imageUrl(product))")
    @Mapping(target = "stockVariant", expression = "java(stockVariant(product, lowStockThreshold))")
    AdminProductSummaryResponse toAdminSummary(ProductEntity product, @Context int lowStockThreshold);

    default BigDecimal minPrice(ProductEntity product) {
        return product.getVariants().stream().map(ProductVariantEntity::getPrice)
                .min(Comparator.naturalOrder()).orElse(null);
    }

    default BigDecimal maxPrice(ProductEntity product) {
        return product.getVariants().stream().map(ProductVariantEntity::getPrice)
                .max(Comparator.naturalOrder()).orElse(null);
    }

    default long variantsCount(ProductEntity product) {
        return product.getVariants().stream().count();
    }

    default long stock(ProductEntity product) {
        return product.getVariants().stream().mapToLong(v -> v.getStockQuantity() - v.getReservedQuantity()).sum();
    }

    default String imageUrl(ProductEntity product) {
        return product.getImages().stream().map(ProductImageEntity::getUrl).limit(1).findFirst().orElse(null);
    }

    default ProductStockVariant stockVariant(ProductEntity product, int lowStockThreshold) {
        int stock = product.getVariants().stream().mapToInt(v -> v.getStockQuantity() - v.getReservedQuantity()).sum();

        if (stock == 0) {
            return ProductStockVariant.OUT_OF_STOCK;
        } else if (stock > 0 && stock < lowStockThreshold) {
            return ProductStockVariant.LOW;
        } else {
            return ProductStockVariant.IN_STOCK;
        }
    }

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "variants", ignore = true)
    ProductEntity toEntity(ProductRequest productRequest);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "variants", ignore = true)
    void updateEntity(ProductRequest request, @MappingTarget ProductEntity productEntity);

    @Mapping(target = "priceFrom", expression = "java(priceFrom(product))")
    @Mapping(target = "compareAtPrice", expression = "java(compareAtPrice(product))")
    @Mapping(target = "mainImageUrl", expression = "java(mainImageUrl(product))")
    @Mapping(target = "inStock", expression = "java(inStock(product))")
    ProductSummaryResponse toSummary(ProductEntity product);

    default BigDecimal priceFrom(ProductEntity product) {
        return product.getVariants().stream().filter(ProductVariantEntity::isActive)
                .map(ProductVariantEntity::getPrice).min(Comparator.naturalOrder())
                .orElse(null);
    }

    default BigDecimal compareAtPrice(ProductEntity product) {
        return product.getVariants().stream().filter(ProductVariantEntity::isActive)
                .min(Comparator.comparing(ProductVariantEntity::getPrice).thenComparing(ProductVariantEntity::getSku))
                .map(ProductVariantEntity::getCompareAtPrice).orElse(null);
    }

    default String mainImageUrl(ProductEntity product) {
        return product.getImages().stream().findFirst().map(ProductImageEntity::getUrl).orElse(null);
    }

    default boolean inStock(ProductEntity product) {
        return product.getVariants().stream().filter(ProductVariantEntity::isActive)
                .anyMatch(v -> v.getStockQuantity() - v.getReservedQuantity() > 0);
    }
}
