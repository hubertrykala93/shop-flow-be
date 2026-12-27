package pl.shopflow.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID>, JpaSpecificationExecutor<ProductEntity> {

    @Query("""
                SELECT p FROM ProductEntity p
                LEFT JOIN FETCH p.images
                JOIN FETCH p.category
                WHERE :status IS NULL OR p.status = :status 
            """)
    Page<ProductEntity> findAll(Pageable pageable, ProductStatus status);

    List<ProductEntity> findAll();

    Optional<ProductEntity> findBySlugAndStatus(String slug, ProductStatus status);

    boolean existsByCategoryId(UUID id);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    @Query("""
                SELECT count(DISTINCT p) FROM ProductEntity p
                JOIN p.variants v
                WHERE p.status = :status
                AND v.active = true
                AND v.stockQuantity - v.reservedQuantity <= :threshold
            """)
    long countLowStock(int threshold, ProductStatus status);
}
