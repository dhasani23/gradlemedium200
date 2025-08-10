package com.gradlemedium200.usermanagement.service;

/**
 * TokenService
 * 
 * Interface for token management operations. This service is responsible for
 * generating, validating, extracting information from, and invalidating security tokens
 * used for user authentication and authorization within the application.
 * 
 * @since 1.0
 */
public interface TokenService {
    
    /**
     * Generates a new authentication token for the specified username.
     * 
     * @param username the username for which to generate a token
     * @return a String representing the generated token
     * @throws IllegalArgumentException if username is null or empty
     */
    String generateToken(String username);
    
    /**
     * Validates whether a token is valid and not expired.
     * 
     * @param token the token to validate
     * @return true if the token is valid, false otherwise
     * @throws IllegalArgumentException if token is null or empty
     */
    boolean validateToken(String token);
    
    /**
     * Extracts the username from a token.
     * 
     * @param token the token from which to extract the username
     * @return the username extracted from the token
     * @throws IllegalArgumentException if token is null or empty
     * @throws SecurityException if the token is invalid or tampered with
     */
    String getUsernameFromToken(String token);
    
    /**
     * Invalidates a token, making it unusable for future authentication.
     * This is typically used for logout operations or when security is compromised.
     * 
     * @param token the token to invalidate
     * @throws IllegalArgumentException if token is null or empty
     * @throws SecurityException if the token is already invalid or tampered with
     */
    void invalidateToken(String token);
    
    // TODO: Add method for token renewal functionality
    
    // TODO: Consider adding method to check token expiration time
    
    // FIXME: Current token format doesn't include scope information for authorization
}