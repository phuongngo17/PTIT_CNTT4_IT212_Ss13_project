package com.technova.shop.dto.response;

import com.technova.shop.entity.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response DTO for User — never exposes password.
 */
@Data
@Builder
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private Role role;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
