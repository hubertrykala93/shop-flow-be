package pl.shopflow.product;

import org.mapstruct.*;
import pl.shopflow.product.dto.AdminProductVariantResponse;
import pl.shopflow.product.dto.ProductVariantRequest;
import pl.shopflow.product.dto.ProductVariantResponse;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductVariantMapper {

    AdminProductVariantResponse toAdminResponse(ProductVariantEntity productVariant);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "reservedQuantity", ignore = true)
    ProductVariantEntity toEntity(ProductVariantRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "reservedQuantity", ignore = true)
    void updateProductVariant(ProductVariantRequest request, @MappingTarget ProductVariantEntity productVariantEntity);

    @Mapping(target = "available", expression = "java(variant.getStockQuantity() - variant.getReservedQuantity() > 0)")
    ProductVariantResponse toResponse(ProductVariantEntity variant);

    @Named("activeVariants")
    default List<ProductVariantResponse> toActiveResponses(List<ProductVariantEntity> variants) {
        return variants.stream().filter(ProductVariantEntity::isActive).map(this::toResponse)
                .toList();
    }
}
