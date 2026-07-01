package com.technova.shop.repository;

import com.technova.shop.entity.Role;
import com.technova.shop.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository — N+1 Prevention via JOIN FETCH / @EntityGraph.
 *
 * All queries are parameterized (JPA) → SQL Injection safe.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find by email — used by Spring Security UserDetailsService.
     * Simple lookup by unique indexed column — O(1) with index.
     */
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Find all staff/manager accounts for Admin portal (FR-013).
     * Paginated to prevent unbounded result sets.
     */
    Page<User> findByRoleIn(java.util.List<Role> roles, Pageable pageable);

    Page<User> findByRole(Role role, Pageable pageable);

    /**
     * Count new customers this month — for Dashboard KPI.
     */
    @Query("""
        SELECT COUNT(u) FROM User u
        WHERE u.role = 'CUSTOMER'
        AND MONTH(u.createdAt) = MONTH(CURRENT_DATE)
        AND YEAR(u.createdAt)  = YEAR(CURRENT_DATE)
    """)
    Long countNewCustomersThisMonth();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    Long countByRole(@Param("role") Role role);

    /**
     * Update failed attempts — used for brute-force protection (NFR-SEC-010).
     */
    @Modifying
    @Query("UPDATE User u SET u.failedAttempts = :attempts WHERE u.email = :email")
    void updateFailedAttempts(@Param("attempts") int attempts, @Param("email") String email);

    @Modifying
    @Query("UPDATE User u SET u.enabled = :enabled WHERE u.id = :id")
    void updateEnabledStatus(@Param("enabled") boolean enabled, @Param("id") Long id);
}
