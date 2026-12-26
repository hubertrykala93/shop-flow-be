package pl.shopflow.product.dto;

import pl.shopflow.product.ProductStatus;
import pl.shopflow.product.VatRate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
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
        List<ProductVariantResponse> variants
) {
}
