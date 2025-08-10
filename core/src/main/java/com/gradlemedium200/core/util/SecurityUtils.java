package com.gradlemedium200.core.util;

import com.gradlemedium200.core.exception.AuthenticationException;
import com.gradlemedium200.core.exception.AuthorizationException;
import com.gradlemedium200.core.security.SecurityContext;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for security-related operations.
 * Provides methods for authentication, authorization, and password handling.
 */
public class SecurityUtils {
    
    private final SecurityContext securityContext;
    
    // Salt length for password hashing
    private static final int SALT_LENGTH = 16;
    // Secure random for salt generation
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    /**
     * Constructor with SecurityContext dependency.
     *
     * @param securityContext the security context to use
     */
    public SecurityUtils(SecurityContext securityContext) {
        if (securityContext == null) {
            throw new IllegalArgumentException("SecurityContext cannot be null");
        }
        this.securityContext = securityContext;
    }
    
    /**
     * Get the username of the currently authenticated user.
     *
     * @return the username of the current user, or null if no user is authenticated
     */
    public String getCurrentUsername() {
        return securityContext.getCurrentUsername();
    }
    
    /**
     * Check if the current user is authenticated.
     *
     * @return true if a user is currently authenticated, false otherwise
     */
    public boolean isAuthenticated() {
        return securityContext.isAuthenticated();
    }
    
    /**
     * Check if the current user has the specified role.
     *
     * @param role the role to check
     * @return true if the current user has the specified role, false otherwise
     * @throws IllegalArgumentException if role is null or empty
     */
    public boolean hasRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be null or empty");
        }
        return securityContext.hasRole(role);
    }
    
    /**
     * Require that the current user is authenticated.
     * 
     * @throws AuthenticationException if the current user is not authenticated
     */
    public void requireAuthentication() {
        if (!isAuthenticated()) {
            throw new AuthenticationException("Authentication required");
        }
    }
    
    /**
     * Require that the current user has the specified role.
     * 
     * @param role the role that is required
     * @throws AuthenticationException if the current user is not authenticated
     * @throws AuthorizationException if the current user does not have the required role
     * @throws IllegalArgumentException if role is null or empty
     */
    public void requireRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be null or empty");
        }
        
        // First check if user is authenticated
        requireAuthentication();
        
        // Then check for the required role
        if (!securityContext.hasRole(role)) {
            throw new AuthorizationException(
                "User does not have the required role", 
                role, 
                securityContext.getCurrentUsername()
            );
        }
    }
    
    /**
     * Hash a password using a secure hashing algorithm.
     * This method generates a random salt and combines it with the password before hashing.
     * The salt is prepended to the hash in the returned string, separated by a colon.
     *
     * @param password the password to hash
     * @return the salted hash of the password
     * @throws IllegalArgumentException if password is null or empty
     */
    public String hashPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        try {
            // Generate a random salt
            byte[] salt = new byte[SALT_LENGTH];
            SECURE_RANDOM.nextBytes(salt);
            
            // Create MessageDigest instance for SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            
            // Add salt to digest
            md.update(salt);
            
            // Add password bytes to digest
            byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
            md.update(passwordBytes);
            
            // Get the hash's bytes
            byte[] hashedBytes = md.digest();
            
            // Convert salt and hash to Base64 for storage
            String saltBase64 = Base64.getEncoder().encodeToString(salt);
            String hashBase64 = Base64.getEncoder().encodeToString(hashedBytes);
            
            // Return salt and hash concatenated
            return saltBase64 + ":" + hashBase64;
        } catch (NoSuchAlgorithmException e) {
            // This should never happen with SHA-256
            throw new RuntimeException("Failed to hash password: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verify that a plain text password matches a hashed password.
     *
     * @param plainPassword the plain text password to verify
     * @param hashedPassword the hashed password to compare against
     * @return true if the password matches, false otherwise
     * @throws IllegalArgumentException if plainPassword or hashedPassword is null or empty
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Plain password cannot be null or empty");
        }
        if (hashedPassword == null || hashedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Hashed password cannot be null or empty");
        }
        
        try {
            // Extract salt and hash from stored password
            String[] parts = hashedPassword.split(":");
            if (parts.length != 2) {
                return false; // Invalid stored password format
            }
            
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] storedHash = Base64.getDecoder().decode(parts[1]);
            
            // Compute hash of provided password with same salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            
            byte[] passwordBytes = plainPassword.getBytes(StandardCharsets.UTF_8);
            md.update(passwordBytes);
            
            byte[] computedHash = md.digest();
            
            // Compare computed hash with stored hash using constant time comparison
            // to prevent timing attacks
            return MessageDigest.isEqual(computedHash, storedHash);
        } catch (NoSuchAlgorithmException | IllegalArgumentException e) {
            // NoSuchAlgorithmException should never happen with SHA-256
            // IllegalArgumentException can happen if the Base64 strings are invalid
            return false;
        }
    }
    
    // TODO: Implement password strength validation
    
    // FIXME: Consider using a more robust password hashing algorithm like bcrypt, PBKDF2, or Argon2
    // in a production environment for better security
}