package pl.shopflow.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductStatus {
    DRAFT("Draft"),
    ACTIVE("Active"),
    ARCHIVED("Archived");

    private final String label;

    public boolean canTransitionTo(ProductStatus status) {
        return switch (this) {
            case DRAFT -> status == ProductStatus.ACTIVE || status == ProductStatus.ARCHIVED;
            case ACTIVE -> status == ProductStatus.ARCHIVED || status == ProductStatus.DRAFT;
            case ARCHIVED -> status == ProductStatus.ACTIVE || status == ProductStatus.DRAFT;
        };
    }
}
