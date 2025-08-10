package com.gradlemedium200.core.validation;

import com.gradlemedium200.core.exception.ValidationException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validator implementation for password validation.
 * This class validates passwords according to configurable security requirements
 * including length, character types, and complexity rules.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
public class PasswordValidator implements Validator {

    /**
     * Minimum required password length.
     */
    private static final int MIN_LENGTH = 8;
    
    /**
     * Flag indicating if passwords must contain at least one uppercase letter.
     */
    private static final boolean REQUIRE_UPPERCASE = true;
    
    /**
     * Flag indicating if passwords must contain at least one lowercase letter.
     */
    private static final boolean REQUIRE_LOWERCASE = true;
    
    /**
     * Flag indicating if passwords must contain at least one digit.
     */
    private static final boolean REQUIRE_DIGIT = true;
    
    /**
     * Flag indicating if passwords must contain at least one special character.
     */
    private static final boolean REQUIRE_SPECIAL_CHAR = true;
    
    /**
     * Pattern for uppercase letter detection.
     */
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    
    /**
     * Pattern for lowercase letter detection.
     */
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    
    /**
     * Pattern for digit detection.
     */
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    
    /**
     * Pattern for special character detection.
     */
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");

    /**
     * Validates a password and throws a ValidationException if validation fails.
     * 
     * @param object The password to validate, as a String
     * @throws ValidationException If the password is invalid
     * @throws IllegalArgumentException If the object is not a String
     */
    @Override
    public void validate(Object object) throws ValidationException {
        if (!(object instanceof String)) {
            throw new IllegalArgumentException("Password must be a String");
        }
        
        String password = (String) object;
        Map<String, String> violations = new HashMap<>();
        
        // Check if password is null or empty
        if (password == null || password.isEmpty()) {
            violations.put("password", "Password cannot be null or empty");
            throw new ValidationException("Invalid password", violations);
        }
        
        // Check password length
        if (password.length() < MIN_LENGTH) {
            violations.put("length", "Password must be at least " + MIN_LENGTH + " characters long");
        }
        
        // Check for uppercase letters if required
        if (REQUIRE_UPPERCASE && !UPPERCASE_PATTERN.matcher(password).find()) {
            violations.put("uppercase", "Password must contain at least one uppercase letter");
        }
        
        // Check for lowercase letters if required
        if (REQUIRE_LOWERCASE && !LOWERCASE_PATTERN.matcher(password).find()) {
            violations.put("lowercase", "Password must contain at least one lowercase letter");
        }
        
        // Check for digits if required
        if (REQUIRE_DIGIT && !DIGIT_PATTERN.matcher(password).find()) {
            violations.put("digit", "Password must contain at least one digit");
        }
        
        // Check for special characters if required
        if (REQUIRE_SPECIAL_CHAR && !SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            violations.put("specialChar", "Password must contain at least one special character");
        }
        
        // Additional complexity checks
        checkForCommonPatterns(password, violations);
        
        // If there are any violations, throw a ValidationException
        if (!violations.isEmpty()) {
            throw new ValidationException("Password validation failed", violations);
        }
    }

    /**
     * Checks if a password is valid without throwing an exception.
     * 
     * @param object The password to validate, as a String
     * @return true if the password is valid, false otherwise
     */
    @Override
    public boolean isValid(Object object) {
        try {
            validate(object);
            return true;
        } catch (ValidationException | IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Checks password for common patterns and weaknesses.
     * 
     * @param password The password to check
     * @param violations Map to store validation violations
     */
    private void checkForCommonPatterns(String password, Map<String, String> violations) {
        // Check for sequential characters
        checkForSequentialCharacters(password, violations);
        
        // Check for repeated characters
        checkForRepeatedCharacters(password, violations);
        
        // Check for common dictionary words
        // TODO: Implement dictionary word check with a proper word list
        
        // Check for keyboard patterns
        // TODO: Implement keyboard pattern detection (e.g., "qwerty", "asdfgh")
    }
    
    /**
     * Checks for sequential characters in the password.
     * 
     * @param password The password to check
     * @param violations Map to store validation violations
     */
    private void checkForSequentialCharacters(String password, Map<String, String> violations) {
        // Common sequences to check for
        String[] sequences = {"abcdefghijklmnopqrstuvwxyz", "01234567890"};
        
        for (String sequence : sequences) {
            // Check for sequences of 3 or more characters
            for (int i = 0; i <= sequence.length() - 3; i++) {
                String subsequence = sequence.substring(i, i + 3);
                if (password.toLowerCase().contains(subsequence)) {
                    violations.put("sequence", "Password contains a sequential pattern: " + subsequence);
                    return;
                }
            }
        }
        
        // Also check for reverse sequences
        for (String sequence : sequences) {
            StringBuilder reversed = new StringBuilder(sequence).reverse();
            for (int i = 0; i <= reversed.length() - 3; i++) {
                String subsequence = reversed.substring(i, i + 3).toString();
                if (password.toLowerCase().contains(subsequence)) {
                    violations.put("sequence", "Password contains a reverse sequential pattern: " + subsequence);
                    return;
                }
            }
        }
    }
    
    /**
     * Checks for repeated characters in the password.
     * 
     * @param password The password to check
     * @param violations Map to store validation violations
     */
    private void checkForRepeatedCharacters(String password, Map<String, String> violations) {
        // Check for 3 or more identical consecutive characters
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && 
                password.charAt(i) == password.charAt(i + 2)) {
                violations.put("repeated", "Password contains repeated characters: " + 
                               password.charAt(i) + password.charAt(i) + password.charAt(i));
                return;
            }
        }
        
        // FIXME: Consider a more sophisticated repeated pattern detection
    }
}