package pl.shopflow.product;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import pl.shopflow.product.dto.ProductRequest;
import pl.shopflow.product.dto.ProductResponse;
import pl.shopflow.product.dto.ProductSummaryResponse;

import java.math.BigDecimal;
import java.util.Comparator;

@Mapper(componentModel = "spring", uses = ProductVariantMapper.class, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductMapper {

    @Mapping(target = "variants", source = "variants", qualifiedByName = "activeVariants")
    ProductResponse toResponse(ProductEntity product);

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
