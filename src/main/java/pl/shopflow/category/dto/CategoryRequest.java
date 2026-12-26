package pl.shopflow.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CategoryRequest(
        @NotBlank(message = "Name is required") @Size(max = 255, message = "Name must be at most {max} characters") String name,
        UUID parentId
) {
}
