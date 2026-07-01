package com.technova.shop.repository;

import com.technova.shop.entity.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * CartRepository — N+1 Prevention via @EntityGraph.
 *
 * Problem: Loading cart without items and products causes:
 *   1 query for cart + N for items + N*M for products.
 *
 * Solution: @EntityGraph loads cart + cartItems + product in ONE query.
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * Find cart by user ID with all items and their products.
     *
     * @EntityGraph uses "cart.items.product" attribute paths:
     *   cart → items (JOIN FETCH) → product (JOIN FETCH)
     *
     * Result: single SQL query with two JOINs.
     */
    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category"})
    @Query("SELECT c FROM Cart c WHERE c.user.id = :userId")
    Optional<Cart> findByUserIdWithItems(@Param("userId") Long userId);

    /**
     * Find cart by user ID without items — for existence check only.
     */
    Optional<Cart> findByUserId(Long userId);

    boolean existsByUserId(Long userId);
}
