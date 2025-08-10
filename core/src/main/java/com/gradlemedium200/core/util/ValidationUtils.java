package com.gradlemedium200.core.util;

import com.gradlemedium200.core.exception.ValidationException;
import java.util.regex.Pattern;

/**
 * Utility class for common validation operations.
 * This class provides static methods for validating objects, strings, emails, etc.
 */
public final class ValidationUtils {

    /**
     * Regular expression pattern for email validation.
     * Matches a standard email format: username@domain.tld
     */
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    
    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private ValidationUtils() {
        throw new AssertionError("ValidationUtils class should not be instantiated");
    }
    
    /**
     * Validates that an object is not null.
     *
     * @param object the object to validate
     * @param fieldName the name of the field (used in error message)
     * @throws ValidationException if the object is null
     */
    public static void validateNotNull(Object object, String fieldName) {
        if (object == null) {
            throw new ValidationException(fieldName + " must not be null");
        }
    }
    
    /**
     * Validates that a string is not empty (null or empty string).
     *
     * @param str the string to validate
     * @param fieldName the name of the field (used in error message)
     * @throws ValidationException if the string is null or empty
     */
    public static void validateNotEmpty(String str, String fieldName) {
        validateNotNull(str, fieldName);
        
        if (str.isEmpty()) {
            throw new ValidationException(fieldName + " must not be empty");
        }
    }
    
    /**
     * Validates that a string is not blank (null, empty, or only whitespace).
     *
     * @param str the string to validate
     * @param fieldName the name of the field (used in error message)
     * @throws ValidationException if the string is null, empty, or contains only whitespace
     */
    public static void validateNotBlank(String str, String fieldName) {
        validateNotEmpty(str, fieldName);
        
        if (str.trim().isEmpty()) {
            throw new ValidationException(fieldName + " must not be blank");
        }
    }
    
    /**
     * Validates that a string is a valid email address.
     *
     * @param email the email address to validate
     * @throws ValidationException if the email is not valid
     */
    public static void validateEmail(String email) {
        validateNotBlank(email, "Email");
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email address format: " + email);
        }
        
        // Additional email validation logic
        if (email.length() > 254) {
            throw new ValidationException("Email address exceeds maximum length (254 characters)");
        }
        
        // Check for domain part
        String[] parts = email.split("@");
        if (parts.length != 2 || parts[1].isEmpty() || !parts[1].contains(".")) {
            throw new ValidationException("Invalid email domain in: " + email);
        }
        
        // TODO: Consider implementing more sophisticated email validation if required
    }
    
    /**
     * Validates that a string has at least the specified minimum length.
     *
     * @param str the string to validate
     * @param fieldName the name of the field (used in error message)
     * @param minLength the minimum required length
     * @throws ValidationException if the string is shorter than the minimum length
     */
    public static void validateMinLength(String str, String fieldName, int minLength) {
        validateNotNull(str, fieldName);
        
        if (str.length() < minLength) {
            throw new ValidationException(
                fieldName + " must be at least " + minLength + " characters long"
            );
        }
    }
    
    /**
     * Validates that a string does not exceed the specified maximum length.
     *
     * @param str the string to validate
     * @param fieldName the name of the field (used in error message)
     * @param maxLength the maximum allowed length
     * @throws ValidationException if the string is longer than the maximum length
     */
    public static void validateMaxLength(String str, String fieldName, int maxLength) {
        validateNotNull(str, fieldName);
        
        if (str.length() > maxLength) {
            throw new ValidationException(
                fieldName + " must not exceed " + maxLength + " characters"
            );
        }
    }
    
    /**
     * Validates that a string matches the specified regular expression pattern.
     *
     * @param str the string to validate
     * @param fieldName the name of the field (used in error message)
     * @param regex the regular expression pattern to match
     * @throws ValidationException if the string doesn't match the pattern
     */
    public static void validateRegex(String str, String fieldName, String regex) {
        validateNotNull(str, fieldName);
        validateNotNull(regex, "Regex pattern");
        
        try {
            if (!Pattern.compile(regex).matcher(str).matches()) {
                throw new ValidationException(fieldName + " does not match required pattern");
            }
        } catch (Exception e) {
            // FIXME: Better error handling for regex compilation errors
            throw new ValidationException("Error validating " + fieldName + " with pattern: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to validate a range of values.
     * This is an example of how the utility class could be extended.
     *
     * @param value the numeric value to check
     * @param fieldName the name of the field (used in error message)
     * @param min the minimum allowed value (inclusive)
     * @param max the maximum allowed value (inclusive)
     * @param <T> the type of the value (must be Comparable)
     * @throws ValidationException if the value is outside the specified range
     */
    public static <T extends Comparable<T>> void validateRange(
            T value, String fieldName, T min, T max) {
        validateNotNull(value, fieldName);
        
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new ValidationException(
                fieldName + " must be between " + min + " and " + max
            );
        }
    }
}