package com.gradlemedium200.core.exception;

/**
 * Exception thrown when authorization fails.
 */
public class AuthorizationException extends RuntimeException {
    
    private final String requiredRole;
    private final String username;
    
    /**
     * Constructs a new authorization exception with the specified detail message.
     *
     * @param message the detail message
     */
    public AuthorizationException(String message) {
        super(message);
        this.requiredRole = null;
        this.username = null;
    }
    
    /**
     * Constructs a new authorization exception with the specified detail message,
     * required role and username.
     *
     * @param message the detail message
     * @param requiredRole the role required for the operation
     * @param username the username of the user who was not authorized
     */
    public AuthorizationException(String message, String requiredRole, String username) {
        super(message);
        this.requiredRole = requiredRole;
        this.username = username;
    }
    
    /**
     * Get the role required for the operation.
     *
     * @return the required role, may be null
     */
    public String getRequiredRole() {
        return requiredRole;
    }
    
    /**
     * Get the username of the user who was not authorized.
     *
     * @return the username, may be null
     */
    public String getUsername() {
        return username;
    }
}