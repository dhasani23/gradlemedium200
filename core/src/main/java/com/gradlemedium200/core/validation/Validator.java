package com.gradlemedium200.core.validation;

import com.gradlemedium200.core.exception.ValidationException;

/**
 * Interface for validation strategies.
 * 
 * This interface defines the contract for validation components in the system.
 * Implementations should provide specific validation logic for different types of objects.
 * 
 * @author gradlemedium200
 * @since 1.0
 */
public interface Validator {
    
    /**
     * Validates an object and throws a ValidationException if validation fails.
     * 
     * @param object the object to validate
     * @throws ValidationException if the object fails validation
     * @throws IllegalArgumentException if the object is of an unexpected type
     */
    void validate(Object object) throws ValidationException;
    
    /**
     * Checks if an object is valid without throwing an exception.
     * 
     * @param object the object to validate
     * @return true if the object is valid, false otherwise
     * @throws IllegalArgumentException if the object is of an unexpected type
     */
    boolean isValid(Object object);
}