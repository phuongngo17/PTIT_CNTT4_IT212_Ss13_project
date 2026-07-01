package com.technova.shop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * OrderItem Entity — line item within an Order.
 *
 * Stores snapshot of product name and price at order time
 * to preserve order history even if product is later modified.
 *
 * N+1 Prevention:
 *   - product is LAZY
 *   - order is LAZY
 *   Loaded together via Order.findByIdWithItems() JOIN FETCH.
 */
@Entity
@Table(name = "order_items", indexes = {
    @Index(name = "idx_order_item_order_id", columnList = "order_id"),
    @Index(name = "idx_order_item_product_id", columnList = "product_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity;

    /**
     * Unit price at order time (snapshot — not affected by future price changes).
     */
    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Product name snapshot at order time.
     */
    @Column(name = "product_name_snapshot", nullable = false, length = 200)
    private String productNameSnapshot;

    // -------------------------------------------------------
    // Relationships — ALL LAZY
    // -------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // -------------------------------------------------------
    // Helper
    // -------------------------------------------------------
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
