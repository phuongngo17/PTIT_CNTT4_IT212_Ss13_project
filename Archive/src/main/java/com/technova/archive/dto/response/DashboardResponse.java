package com.technova.shop.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Response DTO for Admin Dashboard summary (FR-011).
 */
@Data
@Builder
public class DashboardResponse {
    private Long totalProducts;
    private Long todayOrders;
    private BigDecimal monthlyRevenue;
    private Long newCustomersThisMonth;
    private Long totalCustomers;
    private Long pendingOrders;
}
