package com.gradlemedium200.core.security;

/**
 * Interface defining security context operations
 * <p>
 * This interface provides methods for authentication, authorization,
 * and security context management within the application.
 * Implementations of this interface should handle the security
 * aspects of the application including user authentication and
 * role-based access control.
 * </p>
 */
public interface SecurityContext {
    
    /**
     * Get the username of the currently authenticated user
     *
     * @return the username of the current user, or null if no user is authenticated
     */
    String getCurrentUsername();
    
    /**
     * Check if the current user is authenticated
     *
     * @return true if the current user is authenticated, false otherwise
     */
    boolean isAuthenticated();
    
    /**
     * Check if the current user has the specified role
     *
     * @param role the role to check
     * @return true if the current user has the specified role, false otherwise
     * @throws IllegalArgumentException if the role parameter is null or empty
     */
    boolean hasRole(String role);
    
    /**
     * Authenticate a user with the specified username and password
     *
     * @param username the username
     * @param password the password
     * @throws SecurityException if authentication fails
     * @throws IllegalArgumentException if username or password is null or empty
     * 
     * TODO: Consider adding support for multi-factor authentication
     */
    void authenticate(String username, String password);
    
    /**
     * Log out the current user
     * 
     * @throws IllegalStateException if no user is currently authenticated
     */
    void logout();
    
    /**
     * Checks if the current security context has expired
     *
     * @return true if the security context has expired, false otherwise
     * 
     * FIXME: Implement proper timeout handling to prevent session fixation attacks
     */
    default boolean isExpired() {
        // Default implementation always returns false
        // Concrete implementations should override this method with proper timeout logic
        return false;
    }
}