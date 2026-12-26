package pl.shopflow.product.dto;

import java.util.UUID;

public record ProductCategoryResponse(
        UUID id,
        String name,
        String slug
) {
}
