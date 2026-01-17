package com.ecommerce.common.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User context extracted from Gateway headers
 * Used by downstream services to access authenticated user info
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserContext {

    private Long userId;
    private String email;
    private String role;

    /**
     * Thread-local storage for user context
     */
    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    /**
     * Set current user context
     */
    public static void set(UserContext context) {
        CONTEXT.set(context);
    }

    /**
     * Get current user context
     */
    public static UserContext get() {
        return CONTEXT.get();
    }

    /**
     * Clear current user context (call at end of request)
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /**
     * Check if user has specific role
     */
    public boolean hasRole(String roleName) {
        return role != null && role.equals(roleName);
    }

    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return hasRole(SecurityConstants.ROLE_ADMIN);
    }

    /**
     * Check if user is seller
     */
    public boolean isSeller() {
        return hasRole(SecurityConstants.ROLE_SELLER);
    }

    /**
     * Check if user can manage products (ADMIN or SELLER)
     */
    public boolean canManageProducts() {
        return isAdmin() || isSeller();
    }
}
