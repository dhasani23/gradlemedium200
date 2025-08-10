package com.gradlemedium200.core.security;

import com.gradlemedium200.core.exception.AuthorizationException;

/**
 * Utility class for authorization-related operations.
 * Provides methods to check user roles and enforce authorization requirements.
 * 
 * @since 1.0
 */
public class AuthorizationUtils {
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private AuthorizationUtils() {
        throw new IllegalStateException("Utility class should not be instantiated");
    }
    
    /**
     * Require that the current user has the specified role.
     * 
     * @param securityContext the security context to check against
     * @param requiredRole the role that the user must have
     * @throws AuthorizationException if the user does not have the required role
     */
    public static void requireRole(SecurityContext securityContext, String requiredRole) {
        if (requiredRole == null || requiredRole.trim().isEmpty()) {
            throw new IllegalArgumentException("Required role cannot be null or empty");
        }
        
        // First, check if the user is authenticated
        requireAuthentication(securityContext);
        
        // Then check if the user has the required role
        if (!securityContext.hasRole(requiredRole)) {
            String username = securityContext.getCurrentUsername();
            String message = String.format("User '%s' does not have the required role: %s", 
                                          username, requiredRole);
            throw new AuthorizationException(message, requiredRole, username);
        }
    }
    
    /**
     * Require that the current user has any of the specified roles.
     * 
     * @param securityContext the security context to check against
     * @param roles the array of roles, any one of which the user must have
     * @throws AuthorizationException if the user does not have any of the roles
     * @throws IllegalArgumentException if the roles array is null or empty
     */
    public static void requireAnyRole(SecurityContext securityContext, String[] roles) {
        if (roles == null || roles.length == 0) {
            throw new IllegalArgumentException("Roles array cannot be null or empty");
        }
        
        // First, check if the user is authenticated
        requireAuthentication(securityContext);
        
        // Then check if the user has any of the required roles
        for (String role : roles) {
            if (role != null && !role.trim().isEmpty() && securityContext.hasRole(role)) {
                return; // User has at least one of the required roles
            }
        }
        
        // If we get here, the user doesn't have any of the required roles
        String username = securityContext.getCurrentUsername();
        StringBuilder roleList = new StringBuilder();
        for (int i = 0; i < roles.length; i++) {
            if (i > 0) {
                roleList.append(", ");
            }
            roleList.append(roles[i]);
        }
        
        String message = String.format("User '%s' does not have any of the required roles: %s",
                                      username, roleList.toString());
        throw new AuthorizationException(message, roleList.toString(), username);
    }
    
    /**
     * Require that the current user has all of the specified roles.
     * 
     * @param securityContext the security context to check against
     * @param roles the array of roles, all of which the user must have
     * @throws AuthorizationException if the user does not have all of the roles
     * @throws IllegalArgumentException if the roles array is null or empty
     */
    public static void requireAllRoles(SecurityContext securityContext, String[] roles) {
        if (roles == null || roles.length == 0) {
            throw new IllegalArgumentException("Roles array cannot be null or empty");
        }
        
        // First, check if the user is authenticated
        requireAuthentication(securityContext);
        
        // Check each required role
        for (String role : roles) {
            if (role == null || role.trim().isEmpty()) {
                // Skip null or empty roles
                continue;
            }
            
            if (!securityContext.hasRole(role)) {
                String username = securityContext.getCurrentUsername();
                String message = String.format("User '%s' does not have the required role: %s",
                                             username, role);
                throw new AuthorizationException(message, role, username);
            }
        }
        // If we get here, the user has all required roles
    }
    
    /**
     * Require that the current user is authenticated.
     * 
     * @param securityContext the security context to check against
     * @throws AuthorizationException if the user is not authenticated
     */
    public static void requireAuthentication(SecurityContext securityContext) {
        if (securityContext == null) {
            throw new IllegalArgumentException("SecurityContext cannot be null");
        }
        
        if (!securityContext.isAuthenticated()) {
            // FIXME: Consider using a specific AuthenticationException instead
            throw new AuthorizationException("User is not authenticated");
        }
    }
}