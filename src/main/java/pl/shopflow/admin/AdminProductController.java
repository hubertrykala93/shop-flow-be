package pl.shopflow.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.shopflow.admin.dto.AdminProductSummaryResponse;
import pl.shopflow.admin.dto.AdminProductFilter;
import pl.shopflow.common.PageDefaults;
import pl.shopflow.common.PageResponse;
import pl.shopflow.product.ProductService;
import pl.shopflow.admin.dto.AdminProductVariantResponse;
import pl.shopflow.product.dto.ProductRequest;
import pl.shopflow.product.dto.ProductResponse;
import pl.shopflow.product.dto.ProductVariantRequest;

import java.util.UUID;

@Tag(name = "Admin - Products", description = "Product and variant management")
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService service;

    @Operation(summary = "Get all products", description = "Returns a page of products in every status")
    @GetMapping
    public PageResponse<AdminProductSummaryResponse> getAll(@PageableDefault(size = PageDefaults.SIZE, sort =
            "createdAt",
            direction = Sort.Direction.DESC) Pageable pageable, @ModelAttribute AdminProductFilter filter) {
        return service.getAllForAdmin(pageable, filter);
    }

    @Operation(summary = "Create product", description = "Creates a product in DRAFT status; slug is generated from " +
            "the name")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@RequestBody @Valid ProductRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Update product", description = "Updates product data")
    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable UUID id, @RequestBody @Valid ProductRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete product", description = "Permanently deletes a DRAFT product with its variants and " +
            "images. Other statuses return 409")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @Operation(summary = "Publish product", description = "Changes product status to ACTIVE")
    @PostMapping("/{id}/publish")
    public ProductResponse publish(@PathVariable UUID id) {
        return service.publish(id);
    }

    @Operation(summary = "Archive product", description = "Changes product status to ARCHIVED")
    @PostMapping("/{id}/archive")
    public ProductResponse archive(@PathVariable UUID id) {
        return service.archive(id);
    }

    @Operation(summary = "Move product to draft", description = "Changes product status to DRAFT")
    @PostMapping("/{id}/draft")
    public ProductResponse draft(@PathVariable UUID id) {
        return service.draft(id);
    }

    @Operation(summary = "Create variant", description = "Adds a variant to the product; SKU must be unique")
    @PostMapping("/{productId}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductVariantResponse createVariant(@PathVariable UUID productId,
                                                     @RequestBody @Valid ProductVariantRequest request) {
        return service.createVariant(productId, request);
    }

    @Operation(summary = "Update variant", description = "Updates a variant; stock cannot be lower than reserved " +
            "quantity")
    @PutMapping("/{productId}/variants/{id}")
    public AdminProductVariantResponse updateVariant(@PathVariable UUID productId,
                                                     @PathVariable UUID id,
                                                     @RequestBody @Valid ProductVariantRequest request) {
        return service.updateVariant(productId, id, request);
    }
}
