package com.technova.shop.config;

import com.technova.shop.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig — Spring Security 6 configuration with JWT.
 *
 * RBAC Rules (Business Rules BR-002, BR-003, BR-004):
 *   PUBLIC:   /api/v1/auth/**  + GET /api/v1/public/**
 *   STAFF + MANAGER: POST/PUT/DELETE /api/v1/admin/products/**
 *   MANAGER only:    /api/v1/admin/users/**  + /api/v1/admin/statistics/**
 *   CUSTOMER:        /api/v1/orders/**
 *
 * Security:
 *   - CSRF disabled (stateless REST API — JWT-based, no cookies)
 *   - Session: STATELESS
 *   - JWT filter before UsernamePasswordAuthenticationFilter
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — stateless JWT REST API
            .csrf(AbstractHttpConfigurer::disable)

            // Stateless session — no HttpSession
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth

                // ═══════════════════════════════════════════
                // PUBLIC ENDPOINTS (no auth required)
                // ═══════════════════════════════════════════
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/public/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/actuator/health").permitAll()

                // ═══════════════════════════════════════════
                // ADMIN PRODUCT: STAFF + MANAGER
                // BR-003: STAFF chỉ quản lý Product
                // ═══════════════════════════════════════════
                .requestMatchers(HttpMethod.GET, "/api/v1/admin/products/**")
                    .hasAnyRole("STAFF", "MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/v1/admin/products/**")
                    .hasAnyRole("STAFF", "MANAGER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/admin/products/**")
                    .hasAnyRole("STAFF", "MANAGER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/admin/products/**")
                    .hasAnyRole("STAFF", "MANAGER")

                // ═══════════════════════════════════════════
                // ADMIN USER & STATISTICS: MANAGER ONLY
                // BR-004: MANAGER quản lý User Role
                // ═══════════════════════════════════════════
                .requestMatchers("/api/v1/admin/users/**").hasRole("MANAGER")
                .requestMatchers("/api/v1/admin/statistics/**").hasRole("MANAGER")
                .requestMatchers("/api/v1/admin/dashboard/**").hasAnyRole("STAFF", "MANAGER")

                // ═══════════════════════════════════════════
                // ORDER: CUSTOMER only
                // BR-001: User must login before purchase
                // ═══════════════════════════════════════════
                .requestMatchers("/api/v1/orders/**").hasRole("CUSTOMER")

                // All other requests require authentication
                .anyRequest().authenticated()
            )

            // Add JWT filter before Spring's default auth filter
            .addFilterBefore(jwtAuthenticationFilter,
                             UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * BCrypt with cost factor 12 — recommended for production security.
     * NFR-SEC-004: password must not be stored in plaintext.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
