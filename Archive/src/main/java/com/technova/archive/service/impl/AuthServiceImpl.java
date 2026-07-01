package com.technova.shop.service.impl;

import com.technova.shop.dto.request.LoginRequest;
import com.technova.shop.dto.request.RegisterRequest;
import com.technova.shop.dto.response.AuthResponse;
import com.technova.shop.dto.response.UserResponse;
import com.technova.shop.entity.Role;
import com.technova.shop.entity.User;
import com.technova.shop.exception.BusinessException;
import com.technova.shop.exception.DuplicateResourceException;
import com.technova.shop.repository.UserRepository;
import com.technova.shop.security.JwtProvider;
import com.technova.shop.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthServiceImpl — handles user registration and login (FR-001, FR-002).
 *
 * Security:
 *   - Passwords are BCrypt-12 hashed before persistence.
 *   - JWT token is generated via JwtProvider after successful auth.
 *   - Email uniqueness enforced at service level (+ DB unique constraint).
 *   - confirmPassword validated before DB hit.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    /**
     * Register a new Customer account.
     *
     * FR-001 Acceptance Criteria:
     *   ✅ Email uniqueness check → 409 if duplicate
     *   ✅ Password == confirmPassword → 400 if mismatch
     *   ✅ Password hashed with BCrypt before saving
     *   ✅ Returns 201 with UserResponse (no password field)
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validate password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("Password and confirm password do not match");
        }

        // Check email uniqueness (FR-001 AC: 409 Conflict)
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered: " + request.getEmail());
        }

        // Create user entity with hashed password
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(Role.CUSTOMER)
                .enabled(true)
                .build();

        userRepository.save(user);
        log.info("New customer registered: {}", user.getEmail());

        // Generate JWT for immediate login after registration
        String token = jwtProvider.generateToken(user.getEmail());

        return AuthResponse.of(token, jwtProvider.getExpirationMs(), toUserResponse(user));
    }

    /**
     * Authenticate user and return JWT token.
     *
     * FR-002 Acceptance Criteria:
     *   ✅ Returns JWT on success
     *   ✅ 401 on bad credentials
     *   ✅ 403 on disabled account
     */
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        String token = jwtProvider.generateToken(authentication);
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        log.info("User logged in: {}", request.getEmail());
        return AuthResponse.of(token, jwtProvider.getExpirationMs(), toUserResponse(user));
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
