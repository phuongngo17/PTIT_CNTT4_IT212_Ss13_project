package com.technova.shop.service;

import com.technova.shop.dto.request.RegisterRequest;
import com.technova.shop.dto.response.AuthResponse;
import com.technova.shop.entity.Role;
import com.technova.shop.entity.User;
import com.technova.shop.exception.BusinessException;
import com.technova.shop.exception.DuplicateResourceException;
import com.technova.shop.repository.UserRepository;
import com.technova.shop.security.JwtProvider;
import com.technova.shop.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthServiceTest — Unit tests for FR-001 and FR-002.
 *
 * Uses Mockito to isolate service layer from DB and JWT.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtProvider jwtProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new RegisterRequest();
        validRequest.setFullName("Nguyen Van A");
        validRequest.setEmail("test@technova.com");
        validRequest.setPassword("Password123");
        validRequest.setConfirmPassword("Password123");
        validRequest.setPhone("0901234567");
        validRequest.setAddress("123 Le Loi, HCM");
    }

    // ─────────────────────────────────────────────
    // FR-001: User Registration Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("FR-001: Should register new customer successfully")
    void register_Success() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$12$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtProvider.generateToken(anyString())).thenReturn("mock.jwt.token");
        when(jwtProvider.getExpirationMs()).thenReturn(900000L);

        // Act
        AuthResponse response = authService.register(validRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getUser().getEmail()).isEqualTo("test@technova.com");
        assertThat(response.getUser().getRole()).isEqualTo(Role.CUSTOMER);
        verify(userRepository).save(argThat(user ->
                user.getRole() == Role.CUSTOMER &&
                user.getPassword().equals("$2a$12$hashedPassword")
        ));
    }

    @Test
    @DisplayName("FR-001: Should throw 409 when email already exists")
    void register_DuplicateEmail_ThrowsConflict() {
        // Arrange
        when(userRepository.existsByEmail("test@technova.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.register(validRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email already registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("FR-001: Should throw 400 when passwords do not match")
    void register_PasswordMismatch_ThrowsBadRequest() {
        // Arrange
        validRequest.setConfirmPassword("DifferentPassword!");

        // Act & Assert
        assertThatThrownBy(() -> authService.register(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Password and confirm password do not match");

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("FR-001: Password must be hashed (BCrypt) before saving")
    void register_PasswordIsHashed() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$12$bcryptHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtProvider.generateToken(anyString())).thenReturn("token");
        when(jwtProvider.getExpirationMs()).thenReturn(900000L);

        // Act
        authService.register(validRequest);

        // Assert: raw password NEVER saved
        verify(userRepository).save(argThat(user ->
                !user.getPassword().equals("Password123") &&
                user.getPassword().equals("$2a$12$bcryptHash")
        ));
    }
}
