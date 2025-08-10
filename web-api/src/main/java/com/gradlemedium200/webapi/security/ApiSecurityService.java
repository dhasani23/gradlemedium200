package com.gradlemedium200.webapi.security;

/**
 * Interface for API security operations to handle authentication and authorization.
 * This service provides methods for JWT token-based authentication and
 * permission-based authorization for the web API.
 */
public interface ApiSecurityService {

    /**
     * Authenticates a user with their credentials and returns a JWT token.
     * 
     * @param username The username for authentication
     * @param password The password for authentication
     * @return A JWT token string if authentication is successful
     * @throws SecurityException If authentication fails due to invalid credentials
     */
    String authenticate(String username, String password);

    /**
     * Validates a JWT token for authenticity and expiration.
     *
     * @param token The JWT token to validate
     * @return true if the token is valid and not expired, false otherwise
     */
    boolean validateToken(String token);

    /**
     * Extracts the username from a JWT token.
     *
     * @param token The JWT token to extract username from
     * @return The username contained in the token
     * @throws IllegalArgumentException If the token is invalid or cannot be parsed
     */
    String getUsernameFromToken(String token);

    /**
     * Checks if a user has a specific permission.
     * 
     * @param username The username to check permissions for
     * @param permission The permission to verify
     * @return true if the user has the permission, false otherwise
     */
    boolean checkPermission(String username, String permission);

    // TODO: Consider adding method to refresh expired tokens
    
    // TODO: Add method to invalidate tokens on logout
    
    // FIXME: Current token validation doesn't handle clock skew between servers
}