package com.technova.shop.controller;

import com.technova.shop.dto.request.OrderRequest;
import com.technova.shop.dto.request.UpdateOrderStatusRequest;
import com.technova.shop.dto.response.OrderResponse;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * OrderController — Order lifecycle management.
 *
 * POST /api/v1/orders                  → Place order (CUSTOMER, FR-007)
 * GET  /api/v1/orders/history          → My order history (CUSTOMER, FR-008)
 * GET  /api/v1/orders/{id}             → Order detail (CUSTOMER)
 * GET  /api/v1/admin/orders            → All orders (MANAGER, FR-008)
 * PUT  /api/v1/admin/orders/{id}/status → Update status (MANAGER)
 *
 * BR-001: Customer must be logged in to place orders.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    // ═══════════════════════════════════════════════
    // CUSTOMER endpoints
    // ═══════════════════════════════════════════════

    @PostMapping("/api/v1/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Place a new order (checkout)")
    public ResponseEntity<OrderResponse> placeOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(currentUser.getUsername(), request));
    }

    @GetMapping("/api/v1/orders/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my order history")
    public ResponseEntity<PageResponse<OrderResponse>> getOrderHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(
                orderService.getOrderHistory(currentUser.getUsername(), page, size));
    }

    @GetMapping("/api/v1/orders/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get order detail by ID (own orders only)")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(
                orderService.getOrderById(id, currentUser.getUsername()));
    }

    // ═══════════════════════════════════════════════
    // MANAGER endpoints
    // ═══════════════════════════════════════════════

    @GetMapping("/api/v1/admin/orders")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get all orders (admin view)")
    public ResponseEntity<PageResponse<OrderResponse>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(orderService.getAllOrders(status, page, size));
    }

    @PutMapping("/api/v1/admin/orders/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update order status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }
}
