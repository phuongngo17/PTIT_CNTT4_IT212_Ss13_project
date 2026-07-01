package com.technova.shop.repository;

import com.technova.shop.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ProductRepository — N+1 Prevention Strategy.
 *
 * Problem: Fetching products without their category causes N+1:
 *   1 query for products + N queries for each product's category.
 *
 * Solution:
 *   - findAll() returns Page<Product> with LAZY category (for list views
 *     where category is not displayed in full).
 *   - findByIdWithCategory() uses @EntityGraph to JOIN FETCH category
 *     in a single query (for product detail views).
 *   - searchProducts() uses JOIN FETCH category inline.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find product by ID with category JOIN FETCH.
     * Avoids N+1 when displaying product detail with category name.
     *
     * Equivalent SQL:
     *   SELECT p.*, c.* FROM products p
     *   JOIN categories c ON p.category_id = c.id
     *   WHERE p.id = ? AND p.is_deleted = false
     */
    @Query("""
        SELECT p FROM Product p
        JOIN FETCH p.category
        WHERE p.id = :id AND p.isDeleted = false
    """)
    Optional<Product> findByIdWithCategory(@Param("id") Long id);

    /**
     * List all active products with category — paginated.
     * JOIN FETCH prevents N+1 for category in listing views.
     *
     * countQuery is separate to avoid join in COUNT query (performance).
     */
    @Query(
        value = """
            SELECT p FROM Product p
            JOIN FETCH p.category
            WHERE p.isDeleted = false
        """,
        countQuery = "SELECT COUNT(p) FROM Product p WHERE p.isDeleted = false"
    )
    Page<Product> findAllActiveWithCategory(Pageable pageable);

    /**
     * Full-text search by keyword (case-insensitive LIKE).
     * Index on 'name' column (idx_product_name) makes this efficient.
     *
     * For production: consider MySQL FULLTEXT index with MATCH/AGAINST.
     */
    @Query(
        value = """
            SELECT p FROM Product p
            JOIN FETCH p.category c
            WHERE p.isDeleted = false
            AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:categoryId IS NULL OR c.id = :categoryId)
            AND (:minPrice IS NULL OR p.price >= :minPrice)
            AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        """,
        countQuery = """
            SELECT COUNT(p) FROM Product p JOIN p.category c
            WHERE p.isDeleted = false
            AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:categoryId IS NULL OR c.id = :categoryId)
            AND (:minPrice IS NULL OR p.price >= :minPrice)
            AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        """
    )
    Page<Product> searchProducts(
        @Param("keyword") String keyword,
        @Param("categoryId") Long categoryId,
        @Param("minPrice") java.math.BigDecimal minPrice,
        @Param("maxPrice") java.math.BigDecimal maxPrice,
        Pageable pageable
    );

    /**
     * Admin: list all products including deleted ones.
     */
    @Query("""
        SELECT p FROM Product p
        JOIN FETCH p.category
    """)
    Page<Product> findAllWithCategoryAdmin(Pageable pageable);

    /**
     * Top selling products — for Dashboard statistics (FR-012).
     */
    @Query("""
        SELECT p FROM Product p
        JOIN FETCH p.category
        WHERE p.isDeleted = false
        ORDER BY SIZE(p.orderItems) DESC
    """)
    Page<Product> findTopSellingProducts(Pageable pageable);

    Long countByIsDeleted(Boolean isDeleted);
}
