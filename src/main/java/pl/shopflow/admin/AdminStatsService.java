package pl.shopflow.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.shopflow.admin.dto.AdminStatsResponse;
import pl.shopflow.category.CategoryRepository;
import pl.shopflow.config.ShopflowProperties;
import pl.shopflow.product.ProductRepository;
import pl.shopflow.product.ProductStatus;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminStatsService {

    private final ShopflowProperties properties;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public AdminStatsResponse getStats() {
        return new AdminStatsResponse(productRepository.count(), categoryRepository.count(),
                productRepository.countLowStock(properties.lowStockThreshold(), ProductStatus.ACTIVE));
    }
}
