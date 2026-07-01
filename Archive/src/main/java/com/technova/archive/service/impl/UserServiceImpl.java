package com.technova.shop.service.impl;

import com.technova.shop.dto.request.UpdateRoleRequest;
import com.technova.shop.dto.response.DashboardResponse;
import com.technova.shop.dto.response.PageResponse;
import com.technova.shop.dto.response.UserResponse;
import com.technova.shop.entity.OrderStatus;
import com.technova.shop.entity.Role;
import com.technova.shop.entity.User;
import com.technova.shop.exception.BusinessException;
import com.technova.shop.exception.ResourceNotFoundException;
import com.technova.shop.repository.OrderRepository;
import com.technova.shop.repository.ProductRepository;
import com.technova.shop.repository.UserRepository;
import com.technova.shop.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UserServiceImpl — handles staff management and dashboard (FR-011, FR-013).
 *
 * Business Rules:
 *   BR-004: Only MANAGER can change user roles.
 *   Managers cannot change their own role (UC-008 AF-001).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllStaff(int page, int size) {
        Page<UserResponse> result = userRepository
                .findByRoleIn(List.of(Role.STAFF, Role.MANAGER),
                        PageRequest.of(page, size))
                .map(this::toUserResponse);
        return PageResponse.of(result);
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long id, String currentUserEmail, UpdateRoleRequest request) {
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // BR: Manager cannot change their own role (UC-008 AF-001)
        if (targetUser.getEmail().equals(currentUserEmail)) {
            throw new BusinessException("Manager cannot change their own role");
        }

        targetUser.setRole(request.getRole());
        userRepository.save(targetUser);
        log.info("User {} role updated to {} by {}", id, request.getRole(), currentUserEmail);
        return toUserResponse(targetUser);
    }

    @Override
    @Transactional
    public UserResponse toggleUserStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setEnabled(enabled);
        userRepository.save(user);
        log.info("User {} {} by admin", id, enabled ? "enabled" : "disabled");
        return toUserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardSummary() {
        return DashboardResponse.builder()
                .totalProducts(productRepository.countByIsDeleted(false))
                .todayOrders(orderRepository.countTodayOrders())
                .pendingOrders(orderRepository.countByStatus(OrderStatus.PENDING_PAYMENT))
                .newCustomersThisMonth(userRepository.countNewCustomersThisMonth())
                .totalCustomers(userRepository.countByRole(Role.CUSTOMER))
                .build();
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .role(user.getRole())
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
