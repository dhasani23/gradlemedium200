package com.gradlemedium200.core.validation;

import com.gradlemedium200.core.exception.ValidationException;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.HashMap;
import java.util.Map;

/**
 * Validator implementation for email validation.
 * This class validates email addresses according to standard email format rules.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
public class EmailValidator implements Validator {

    /**
     * Regular expression pattern for validating email addresses.
     * The pattern checks for a standard email format with username, @ symbol, and domain.
     * It validates that:
     * - Username contains valid characters (alphanumeric, dots, underscores, hyphens, plus signs)
     * - Domain has valid characters and format
     * - TLD has at least 2 characters
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    /**
     * Maximum allowed length for an email address.
     * RFC 5321 specifies that the maximum length for an email address is 254 characters.
     */
    private static final int MAX_EMAIL_LENGTH = 254;

    /**
     * Validates an email address and throws a ValidationException if validation fails.
     * 
     * @param object The email address to validate, as a String
     * @throws ValidationException If the email is invalid
     * @throws IllegalArgumentException If the object is not a String
     */
    @Override
    public void validate(Object object) {
        if (!(object instanceof String)) {
            throw new IllegalArgumentException("Email must be a String");
        }
        
        String email = (String) object;
        Map<String, String> violations = new HashMap<>();
        
        // Check if email is null or empty
        if (email == null || email.trim().isEmpty()) {
            violations.put("email", "Email cannot be null or empty");
            throw new ValidationException("Invalid email", violations);
        }
        
        // Check email length
        if (email.length() > MAX_EMAIL_LENGTH) {
            violations.put("email", "Email exceeds maximum length of " + MAX_EMAIL_LENGTH + " characters");
            throw new ValidationException("Invalid email", violations);
        }
        
        // Check email format using regex
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        if (!matcher.matches()) {
            violations.put("email", "Invalid email format");
            throw new ValidationException("Invalid email", violations);
        }
        
        // Additional validation logic
        validateEmailParts(email, violations);
        
        if (!violations.isEmpty()) {
            throw new ValidationException("Invalid email", violations);
        }
    }

    /**
     * Checks if an email is valid without throwing an exception.
     * 
     * @param object The email address to validate, as a String
     * @return true if the email is valid, false otherwise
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
     * Performs additional validation on the parts of the email address.
     * 
     * @param email The email address to validate
     * @param violations Map to store validation violations
     */
    private void validateEmailParts(String email, Map<String, String> violations) {
        String[] parts = email.split("@");
        
        // This shouldn't happen if the regex match passed, but check anyway
        if (parts.length != 2) {
            violations.put("email", "Email must contain exactly one @ symbol");
            return;
        }
        
        String username = parts[0];
        String domain = parts[1];
        
        // Check username length
        if (username.length() == 0) {
            violations.put("email", "Username part cannot be empty");
        }
        
        // Check for consecutive dots in username
        if (username.contains("..")) {
            violations.put("email", "Username cannot contain consecutive dots");
        }
        
        // Check domain parts
        String[] domainParts = domain.split("\\.");
        
        // FIXME: Add more comprehensive domain validation
        
        // Check for specific TLDs or validate against a known list
        // TODO: Consider implementing a more extensive TLD validation using a predefined list
        
        // Check for IP address style domains
        if (domain.matches("^\\[.*\\]$")) {
            // TODO: Implement proper IP address validation if IP style domains need to be supported
        }
    }
}