package com.technova.shop.entity;

/**
 * Order status lifecycle:
 * PENDING_PAYMENT → PAID → PROCESSING → SHIPPED → DELIVERED
 *                 └──────────────────────────────→ CANCELLED
 *                 └──────────────────────────────→ PAYMENT_FAILED
 */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    PAYMENT_FAILED
}
