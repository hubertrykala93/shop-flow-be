package pl.shopflow.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductStockVariant {
    OUT_OF_STOCK("Out of Stock"),
    LOW("Low"),
    IN_STOCK("In Stock");

    private final String label;
}
