package com.technova.shop.repository;

import com.technova.shop.entity.Order;
import com.technova.shop.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * OrderRepository — N+1 Prevention Strategy.
 *
 * Problem: Loading an order without JOIN FETCHing its items causes N+1:
 *   1 query for order + N queries for each order's items
 *   + N*M queries for each item's product.
 *
 * Solution:
 *   - findByIdWithItems(): JOIN FETCH order → items → product in ONE query.
 *   - findByUserWithItems(): JOIN FETCH for order history page.
 *   - findAllWithItems(): Admin view — JOIN FETCH all.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Load one order with all its items and products in a SINGLE query.
     * Prevents 1 + N + N*M query problem.
     *
     * SQL equivalent:
     *   SELECT o.*, oi.*, p.* FROM orders o
     *   JOIN order_items oi ON oi.order_id = o.id
     *   JOIN products p ON oi.product_id = p.id
     *   WHERE o.id = ?
     */
    @Query("""
        SELECT DISTINCT o FROM Order o
        JOIN FETCH o.items i
        JOIN FETCH i.product
        JOIN FETCH o.user
        WHERE o.id = :id
    """)
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    /**
     * Customer order history — JOIN FETCH items + products.
     * Paginated to prevent unbounded results.
     */
    @Query(
        value = """
            SELECT DISTINCT o FROM Order o
            JOIN FETCH o.items i
            JOIN FETCH i.product
            WHERE o.user.id = :userId
            ORDER BY o.createdAt DESC
        """,
        countQuery = "SELECT COUNT(o) FROM Order o WHERE o.user.id = :userId"
    )
    Page<Order> findByUserWithItems(@Param("userId") Long userId, Pageable pageable);

    /**
     * Admin: all orders with user info — paginated.
     */
    @Query(
        value = """
            SELECT DISTINCT o FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.product
            WHERE (:status IS NULL OR o.status = :status)
            ORDER BY o.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(o) FROM Order o
            WHERE (:status IS NULL OR o.status = :status)
        """
    )
    Page<Order> findAllWithUserAndItems(@Param("status") OrderStatus status, Pageable pageable);

    /**
     * Revenue statistics — sum of PAID orders in date range (FR-012).
     */
    @Query("""
        SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o
        WHERE o.status IN ('PAID','PROCESSING','SHIPPED','DELIVERED')
        AND o.createdAt BETWEEN :start AND :end
    """)
    BigDecimal sumRevenueBetween(@Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);

    /**
     * Count today's orders — Dashboard KPI.
     */
    @Query("""
        SELECT COUNT(o) FROM Order o
        WHERE CAST(o.createdAt AS date) = CURRENT_DATE
    """)
    Long countTodayOrders();

    /**
     * Count pending orders — Dashboard KPI.
     */
    Long countByStatus(OrderStatus status);
}
