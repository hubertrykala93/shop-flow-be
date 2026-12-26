package pl.shopflow.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSummaryResponse(UUID id, String slug, String name, String brand, BigDecimal priceFrom,
                                     BigDecimal compareAtPrice, String mainImageUrl, BigDecimal averageRating,
                                     boolean inStock) {
}
