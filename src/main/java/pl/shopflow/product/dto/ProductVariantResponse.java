package pl.shopflow.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductVariantResponse(UUID id, String sku, String name, BigDecimal price, BigDecimal compareAtPrice,
                                     boolean available) {
}
