package pl.shopflow.product;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.shopflow.common.PageDefaults;
import pl.shopflow.common.PageResponse;
import pl.shopflow.product.dto.ProductResponse;
import pl.shopflow.product.dto.ProductSummaryResponse;

@Tag(name = "Products", description = "Public product catalog")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService service;

    @Operation(summary = "Get active products", description = "Returns a page of products with status ACTIVE")
    @GetMapping
    public PageResponse<ProductSummaryResponse> getAll(@PageableDefault(size = PageDefaults.SIZE, sort = "createdAt",
            direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getAll(pageable);
    }

    @Operation(summary = "Get product by slug", description = "Returns product details for the given slug")
    @GetMapping("/{slug}")
    public ProductResponse get(@PathVariable String slug) {
        return service.get(slug);
    }
}
