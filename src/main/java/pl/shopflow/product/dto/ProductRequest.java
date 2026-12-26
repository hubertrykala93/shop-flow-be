package pl.shopflow.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.shopflow.product.VatRate;

import java.util.UUID;

public record ProductRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most {max} characters")
        String name,

        @Size(max = 5000, message = "Description must be at most {max} characters")
        String description,

        @NotBlank(message = "Brand is required")
        @Size(max = 255, message = "Brand must be at most {max} characters")
        String brand,

        @NotNull(message = "Category is required")
        UUID categoryId,

        @NotNull(message = "VAT rate is required")
        VatRate vatRate
) {
}
