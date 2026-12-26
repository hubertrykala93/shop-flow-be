package pl.shopflow.product.dto;

import java.util.UUID;

public record ProductImageResponse(
        UUID id,
        String url,
        String alt
) {
}
