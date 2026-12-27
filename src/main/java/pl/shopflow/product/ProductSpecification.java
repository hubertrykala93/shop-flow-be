package pl.shopflow.product;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<ProductEntity> hasStatus(ProductStatus status) {
        return (root, criteriaQuery, criteriaBuilder) ->
                status == null ? null : criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<ProductEntity> nameOrSkuContains(String search) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (search == null || search.isBlank()) {
                return null;
            }

            String pattern = "%" + search.strip().toLowerCase() + "%";

            Predicate nameMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern);

            Subquery<UUID> skuMatch = criteriaQuery.subquery(UUID.class);
            Root<ProductVariantEntity> variant = skuMatch.from(ProductVariantEntity.class);
            skuMatch.select(variant.get("id"))
                    .where(
                            criteriaBuilder.equal(variant.get("product"), root),
                            criteriaBuilder.like(criteriaBuilder.lower(variant.get("sku")), pattern)
                    );

            return criteriaBuilder.or(nameMatches, criteriaBuilder.exists(skuMatch));
        };
    }

    public static Specification<ProductEntity> inCategory(UUID categoryId) {
        return (root, criteriaQuery, criteriaBuilder) ->
                categoryId == null ? null : criteriaBuilder.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<ProductEntity> lowStock(Boolean lowStock, int lowStockThreshold) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (!Boolean.TRUE.equals(lowStock)) {
                return null;
            }

            Subquery<Long> stockSum = criteriaQuery.subquery(Long.class);
            Root<ProductVariantEntity> variant = stockSum.from(ProductVariantEntity.class);

            Expression<Integer> available = criteriaBuilder.diff(
                    variant.get("stockQuantity"),
                    variant.get("reservedQuantity")
            );

            Expression<Long> totalAvailable = criteriaBuilder.coalesce(criteriaBuilder.sumAsLong(available), 0L);

            stockSum.select(totalAvailable).where(criteriaBuilder.equal(variant.get("product"), root));

            return criteriaBuilder.lt(stockSum, (long) lowStockThreshold);
        };
    }
}
