package com.technova.shop.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * CartItem Entity — a product line item within a Cart.
 *
 * N+1 Prevention:
 *   - product is LAZY
 *   - cart is LAZY
 *   Loaded together via Cart @EntityGraph("cart-with-items-and-products").
 */
@Entity
@Table(name = "cart_items", indexes = {
    @Index(name = "idx_cart_item_cart_id", columnList = "cart_id"),
    @Index(name = "idx_cart_item_product_id", columnList = "product_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity;

    // -------------------------------------------------------
    // Relationships — ALL LAZY
    // -------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}
