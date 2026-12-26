package pl.shopflow.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AdminProductVariantResponse(UUID id, String sku, String name, BigDecimal price, BigDecimal compareAtPrice,
                                          int stockQuantity, int reservedQuantity, boolean active) {
}
