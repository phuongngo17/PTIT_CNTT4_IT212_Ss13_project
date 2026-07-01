package com.technova.shop.controller;

import com.technova.shop.dto.request.UpdateRoleRequest;
import com.technova.shop.dto.response.DashboardResponse;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.dto.response.UserResponse;
import com.technova.shop.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * AdminUserController — User and role management (MANAGER only).
 *
 * GET  /api/v1/admin/users                    → List staff (FR-013)
 * PUT  /api/v1/admin/users/{id}/role          → Update role (FR-013)
 * PUT  /api/v1/admin/users/{id}/status        → Enable/disable account
 * GET  /api/v1/admin/dashboard/summary        → KPI dashboard (FR-011)
 *
 * Access: MANAGER only (BR-004).
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Admin - Users", description = "User and role management (Manager only)")
@SecurityRequirement(name = "bearerAuth")
public class AdminUserController {

    private final UserService userService;

    @GetMapping("/api/v1/admin/users")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "List all staff accounts")
    public ResponseEntity<PageResponse<UserResponse>> getAllStaff(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userService.getAllStaff(page, size));
    }

    @PutMapping("/api/v1/admin/users/{id}/role")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update user role (cannot change own role)")
    public ResponseEntity<UserResponse> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(
                userService.updateUserRole(id, currentUser.getUsername(), request));
    }

    @PutMapping("/api/v1/admin/users/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Enable or disable a user account")
    public ResponseEntity<UserResponse> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        return ResponseEntity.ok(userService.toggleUserStatus(id, enabled));
    }

    @GetMapping("/api/v1/admin/dashboard/summary")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER')")
    @Operation(summary = "Get dashboard KPI summary")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(userService.getDashboardSummary());
    }
}
