package pl.shopflow.admin.dto;

import pl.shopflow.product.ProductStatus;
import pl.shopflow.product.ProductStockVariant;
import pl.shopflow.product.VatRate;
import pl.shopflow.product.dto.ProductCategoryResponse;
import pl.shopflow.product.dto.ProductImageResponse;
import pl.shopflow.product.dto.ProductVariantResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdminProductSummaryResponse(
        UUID id,
        Instant createdAt,
        Instant updatedAt,
        String name,
        String slug,
        String description,
        String brand,
        ProductCategoryResponse category,
        VatRate vatRate,
        ProductStatus status,
        BigDecimal averageRating,
        List<ProductImageResponse> images,
        List<ProductVariantResponse> variants,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        long stock,
        long variantsCount,
        String imageUrl,
        ProductStockVariant stockVariant
) {

}
