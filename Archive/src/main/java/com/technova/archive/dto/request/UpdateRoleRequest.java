package com.technova.shop.dto.request;

import com.technova.shop.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request DTO for updating a user's role (FR-013).
 * Manager only.
 */
@Data
public class UpdateRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;
}
