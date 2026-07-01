package com.technova.shop.entity;

/**
 * Role enum — RBAC roles for Smart E-Shop
 *
 * CUSTOMER : End-user buyer
 * STAFF    : Warehouse staff — manage products only
 * MANAGER  : Full admin access — stats + role management
 */
public enum Role {
    CUSTOMER,
    STAFF,
    MANAGER
}
