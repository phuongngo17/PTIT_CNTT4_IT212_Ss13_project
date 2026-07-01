package com.technova.shop.dto.request;

import com.technova.shop.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request DTO for updating order status (FR-008 — Manager).
 */
@Data
public class UpdateOrderStatusRequest {

    @NotNull(message = "Status is required")
    private OrderStatus status;
}
