package com.technova.shop.service;

import com.technova.shop.dto.request.UpdateRoleRequest;
import com.technova.shop.dto.response.DashboardResponse;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.dto.response.UserResponse;

public interface UserService {
    PageResponse<UserResponse> getAllStaff(int page, int size);
    UserResponse updateUserRole(Long id, String currentUserEmail, UpdateRoleRequest request);
    UserResponse toggleUserStatus(Long id, boolean enabled);
    DashboardResponse getDashboardSummary();
}
