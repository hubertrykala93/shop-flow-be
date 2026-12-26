package pl.shopflow.admin;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.shopflow.category.CategoryService;
import pl.shopflow.category.dto.CategoryRequest;
import pl.shopflow.category.dto.CategoryResponse;

import java.util.List;
import java.util.UUID;

@Tag(name = "Admin - Categories", description = "Category management")
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService service;

    @Operation(summary = "Get category tree", description = "Returns all categories as a tree of parents and children")
    @GetMapping
    public List<CategoryResponse> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Create category", description = "Creates a category; slug is generated from the name")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@RequestBody @Valid CategoryRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Update category", description = "Updates name and parent; rejects slug conflicts and cycles")
    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable UUID id, @RequestBody @Valid CategoryRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete category", description = "Deletes a category without products and child categories")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
