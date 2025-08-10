package com.gradlemedium200.core.exception;

import java.util.HashMap;
import java.util.Map;

/**
 * Exception thrown when validation fails.
 * Can store multiple validation violations with field names and error messages.
 */
public class ValidationException extends RuntimeException {
    
    private final Map<String, String> violations;
    
    /**
     * Constructs a new ValidationException with the specified message.
     *
     * @param message the detail message
     */
    public ValidationException(String message) {
        super(message);
        this.violations = new HashMap<>();
    }
    
    /**
     * Constructs a new ValidationException with the specified message and violations map.
     *
     * @param message the detail message
     * @param violations map of validation violations (field name -> error message)
     */
    public ValidationException(String message, Map<String, String> violations) {
        super(message);
        this.violations = violations != null ? new HashMap<>(violations) : new HashMap<>();
    }
    
    /**
     * Get the map of validation violations.
     *
     * @return map of validation violations (field name -> error message)
     */
    public Map<String, String> getViolations() {
        return new HashMap<>(violations);
    }
    
    /**
     * Add a validation violation.
     *
     * @param field the field name
     * @param message the error message
     */
    public void addViolation(String field, String message) {
        violations.put(field, message);
    }
    
    /**
     * Checks if this exception has any validation violations.
     *
     * @return true if there are any violations, false otherwise
     */
    public boolean hasViolations() {
        return !violations.isEmpty();
    }
}