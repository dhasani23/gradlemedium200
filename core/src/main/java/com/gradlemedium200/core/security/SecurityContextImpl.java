package com.gradlemedium200.core.security;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.gradlemedium200.core.exception.AuthenticationException;

/**
 * Implementation of SecurityContext interface.
 * This class provides thread-local storage of security information such as
 * the current username, roles, and authentication status.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
public class SecurityContextImpl implements SecurityContext {

    // ThreadLocal storage for security information
    private static final ThreadLocal<String> currentUsername = new ThreadLocal<>();
    private static final ThreadLocal<Set<String>> currentRoles = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> authenticated = new ThreadLocal<>();
    
    /**
     * Get the username of the currently authenticated user.
     * 
     * @return The username of the current user, or null if not authenticated
     */
    @Override
    public String getCurrentUsername() {
        return currentUsername.get();
    }
    
    /**
     * Check if the current user is authenticated.
     * 
     * @return true if the user is authenticated, false otherwise
     */
    @Override
    public boolean isAuthenticated() {
        Boolean auth = authenticated.get();
        return auth != null && auth;
    }
    
    /**
     * Check if the current user has the specified role.
     * 
     * @param role The role to check
     * @return true if the user has the specified role, false otherwise
     */
    @Override
    public boolean hasRole(String role) {
        if (!isAuthenticated() || role == null) {
            return false;
        }
        
        Set<String> roles = currentRoles.get();
        return roles != null && roles.contains(role);
    }
    
    /**
     * Authenticate a user with the specified username and password.
     * 
     * @param username The username of the user
     * @param password The password of the user
     * @throws AuthenticationException if authentication fails
     */
    @Override
    public void authenticate(String username, String password) {
        // FIXME: Implement actual authentication logic with password verification
        // This is a placeholder implementation for now
        
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Username cannot be null or empty");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new AuthenticationException("Password cannot be null or empty");
        }
        
        // TODO: Integrate with a UserService to verify credentials
        if ("invalid".equals(username)) {
            throw new AuthenticationException("Invalid credentials");
        }
        
        // Set the security context if authentication succeeds
        setCurrentUser(username, new HashSet<>());
        authenticated.set(true);
    }
    
    /**
     * Log out the current user.
     */
    @Override
    public void logout() {
        clearContext();
    }
    
    /**
     * Set the current user for testing or integration purposes.
     * This method bypasses normal authentication.
     * 
     * @param username The username to set
     * @param roles The roles to assign to the user
     */
    public void setCurrentUser(String username, Set<String> roles) {
        if (username == null) {
            throw new IllegalArgumentException("Username cannot be null");
        }
        
        currentUsername.set(username);
        
        if (roles == null) {
            currentRoles.set(Collections.emptySet());
        } else {
            currentRoles.set(new HashSet<>(roles));
        }
        
        authenticated.set(true);
    }
    
    /**
     * Clear the security context.
     * This removes all user information from thread-local storage.
     */
    public void clearContext() {
        currentUsername.remove();
        currentRoles.remove();
        authenticated.remove();
    }
}