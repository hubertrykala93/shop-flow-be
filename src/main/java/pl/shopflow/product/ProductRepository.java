package pl.shopflow.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {

    @Query("""
                SELECT p FROM ProductEntity p
                LEFT JOIN FETCH p.images
                JOIN FETCH p.category
                WHERE :status IS NULL OR p.status = :status 
            """)
    Page<ProductEntity> findAll(Pageable pageable, ProductStatus status);

    @Query("""
                SELECT p FROM ProductEntity p
                LEFT JOIN FETCH p.images
                JOIN FETCH p.category        
            """)
    Page<ProductEntity> findAllForAdmin(Pageable pageable);

    List<ProductEntity> findAll();
    
    Optional<ProductEntity> findBySlugAndStatus(String slug, ProductStatus status);

    boolean existsByCategoryId(UUID id);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);
}
