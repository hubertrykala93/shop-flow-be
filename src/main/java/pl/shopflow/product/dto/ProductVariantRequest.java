package pl.shopflow.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductVariantRequest(
        @NotBlank(message = "SKU is required")
        @Size(max = 255, message = "SKU must be at most {max} characters")
        String sku,

        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most {max} characters")
        String name,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Price must have at most {integer} digits and {fraction} decimal places")
        BigDecimal price,

        @Positive(message = "Compare-at price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Compare-at price must have at most {integer} digits and {fraction} decimal places")
        BigDecimal compareAtPrice,

        @NotNull(message = "Stock quantity is required")
        @PositiveOrZero(message = "Stock quantity cannot be negative")
        Integer stockQuantity
) {
}
