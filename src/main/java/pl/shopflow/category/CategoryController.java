package pl.shopflow.category;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.shopflow.category.dto.CategoryResponse;

import java.util.List;

@Tag(name = "Categories", description = "Public category tree")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService service;

    @Operation(summary = "Get category tree", description = "Returns all categories as a tree of parents and children")
    @GetMapping
    public List<CategoryResponse> getAll() {
        return service.getAll();
    }
}
