package com.gradlemedium200.core.security;

import com.gradlemedium200.core.exception.AuthenticationException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * Utility class for authentication-related operations.
 * Provides methods for password hashing, verification, generation, and strength validation.
 */
public class AuthenticationUtils {

    private static final String HASH_ALGORITHM = "SHA-512";
    private static final int SALT_LENGTH = 16;
    private static final String SALT_DELIMITER = ":";
    
    // Password strength requirements
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_NUMBER = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL_CHAR = Pattern.compile("[!@#$%^&*(),.?\":{}|<>]");
    
    // Character sets for random password generation
    private static final String LOWERCASE_CHARS = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBER_CHARS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*(),.?\":{}|<>";
    
    // SecureRandom for cryptographically strong random values
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    /**
     * Hash a password using a secure hashing algorithm.
     * The method generates a random salt and combines it with the password before hashing.
     * The salt is stored alongside the hash in the returned string, separated by a delimiter.
     *
     * @param password The plain text password to hash
     * @return A string containing the salt and password hash
     * @throws AuthenticationException If the hashing algorithm is not available
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new AuthenticationException("Password cannot be null or empty");
        }
        
        try {
            // Generate a random salt
            byte[] salt = new byte[SALT_LENGTH];
            SECURE_RANDOM.nextBytes(salt);
            
            // Get a message digest instance with the specified algorithm
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            
            // Add salt to the digest
            md.update(salt);
            
            // Hash the password
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // Encode salt and hashed password as Base64 strings
            String saltString = Base64.getEncoder().encodeToString(salt);
            String hashString = Base64.getEncoder().encodeToString(hashedPassword);
            
            // Combine salt and hash with delimiter for storage
            return saltString + SALT_DELIMITER + hashString;
            
        } catch (NoSuchAlgorithmException e) {
            // This should not happen with standard Java installations
            throw new AuthenticationException("Failed to hash password: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verify that a plain text password matches a hashed password.
     * The method extracts the salt from the stored hash, applies it to the plain password,
     * and compares the resulting hash with the stored hash.
     *
     * @param plainPassword The plain text password to verify
     * @param hashedPassword The stored hashed password (including salt)
     * @return true if the password matches, false otherwise
     * @throws AuthenticationException If the password format is invalid or if the hashing algorithm is not available
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            return false;
        }
        
        if (hashedPassword == null || !hashedPassword.contains(SALT_DELIMITER)) {
            throw new AuthenticationException("Invalid hashed password format");
        }
        
        try {
            // Split the stored value to extract salt and hash
            String[] parts = hashedPassword.split(SALT_DELIMITER);
            if (parts.length != 2) {
                throw new AuthenticationException("Invalid hashed password format");
            }
            
            String saltString = parts[0];
            String hashString = parts[1];
            
            // Decode the salt
            byte[] salt = Base64.getDecoder().decode(saltString);
            
            // Get a message digest instance with the specified algorithm
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            
            // Add salt to the digest
            md.update(salt);
            
            // Hash the plain password with the same salt
            byte[] hashedPlainPassword = md.digest(plainPassword.getBytes());
            
            // Encode the result as Base64
            String hashedPlainPasswordString = Base64.getEncoder().encodeToString(hashedPlainPassword);
            
            // Compare with the stored hash
            return hashString.equals(hashedPlainPasswordString);
            
        } catch (NoSuchAlgorithmException e) {
            throw new AuthenticationException("Failed to verify password: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException("Invalid Base64 encoding in stored password", e);
        }
    }
    
    /**
     * Generate a random password of the specified length.
     * The generated password includes a mix of lowercase letters, uppercase letters, 
     * numbers, and special characters to ensure strength.
     *
     * @param length The length of the password to generate (must be at least 8)
     * @return A randomly generated password
     * @throws AuthenticationException If the requested length is too short
     */
    public static String generateRandomPassword(int length) {
        if (length < MIN_PASSWORD_LENGTH) {
            throw new AuthenticationException("Password length must be at least " + MIN_PASSWORD_LENGTH);
        }
        
        StringBuilder password = new StringBuilder(length);
        String allChars = LOWERCASE_CHARS + UPPERCASE_CHARS + NUMBER_CHARS + SPECIAL_CHARS;
        
        // Ensure the password contains at least one of each type of character
        password.append(LOWERCASE_CHARS.charAt(SECURE_RANDOM.nextInt(LOWERCASE_CHARS.length())));
        password.append(UPPERCASE_CHARS.charAt(SECURE_RANDOM.nextInt(UPPERCASE_CHARS.length())));
        password.append(NUMBER_CHARS.charAt(SECURE_RANDOM.nextInt(NUMBER_CHARS.length())));
        password.append(SPECIAL_CHARS.charAt(SECURE_RANDOM.nextInt(SPECIAL_CHARS.length())));
        
        // Fill the rest with random characters from all sets
        for (int i = 4; i < length; i++) {
            password.append(allChars.charAt(SECURE_RANDOM.nextInt(allChars.length())));
        }
        
        // Shuffle the password to avoid predictable pattern
        // (first lowercase, then uppercase, etc.)
        char[] passwordArray = password.toString().toCharArray();
        for (int i = 0; i < passwordArray.length; i++) {
            int randomIndex = SECURE_RANDOM.nextInt(passwordArray.length);
            char temp = passwordArray[i];
            passwordArray[i] = passwordArray[randomIndex];
            passwordArray[randomIndex] = temp;
        }
        
        return new String(passwordArray);
    }
    
    /**
     * Check if a password meets the strength requirements.
     * A strong password must:
     * - Be at least 8 characters long
     * - Contain at least one uppercase letter
     * - Contain at least one lowercase letter
     * - Contain at least one number
     * - Contain at least one special character
     *
     * @param password The password to check
     * @return true if the password meets all strength requirements, false otherwise
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        
        // Check for all required character types
        boolean hasUppercase = HAS_UPPERCASE.matcher(password).find();
        boolean hasLowercase = HAS_LOWERCASE.matcher(password).find();
        boolean hasNumber = HAS_NUMBER.matcher(password).find();
        boolean hasSpecialChar = HAS_SPECIAL_CHAR.matcher(password).find();
        
        // Password must meet all criteria to be considered strong
        return hasUppercase && hasLowercase && hasNumber && hasSpecialChar;
    }
    
    // Private constructor to prevent instantiation
    private AuthenticationUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}