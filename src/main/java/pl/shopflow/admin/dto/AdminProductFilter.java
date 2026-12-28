package pl.shopflow.admin.dto;

import pl.shopflow.product.ProductStatus;

import java.util.UUID;

public record AdminProductFilter(String search, ProductStatus status, UUID categoryId, Boolean lowStock) {
}
