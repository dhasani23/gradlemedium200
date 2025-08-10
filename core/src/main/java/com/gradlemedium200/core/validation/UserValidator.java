package com.gradlemedium200.core.validation;

import com.gradlemedium200.core.exception.ValidationException;
import com.gradlemedium200.core.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validator implementation for user validation.
 * This class validates user objects and their properties to ensure they meet
 * the application's business requirements.
 */
@Component
public class UserValidator implements Validator {

    private static final int USERNAME_MIN_LENGTH = 3;
    private static final int USERNAME_MAX_LENGTH = 50;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{3,50}$");

    private final EmailValidator emailValidator;
    private final PasswordValidator passwordValidator;

    /**
     * Constructor with dependencies.
     *
     * @param emailValidator Validator for email validation
     * @param passwordValidator Validator for password validation
     */
    @Autowired
    public UserValidator(EmailValidator emailValidator, PasswordValidator passwordValidator) {
        this.emailValidator = emailValidator;
        this.passwordValidator = passwordValidator;
    }

    /**
     * Validate a user and throw a ValidationException if validation fails.
     *
     * @param object The object to validate (should be a User)
     * @throws ValidationException if the user is invalid
     */
    @Override
    public void validate(Object object) {
        if (!(object instanceof User)) {
            throw new ValidationException("Object is not a User");
        }

        User user = (User) object;
        Map<String, String> violations = new HashMap<>();

        // Validate username
        try {
            validateUsername(user.getUsername());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }

        // Validate email
        try {
            emailValidator.validate(user.getEmail());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }

        // Validate password if it's a new user (passwordHash is null)
        if (user.getId() == null && user.getPasswordHash() == null) {
            violations.put("password", "Password is required");
        }

        // Check first name and last name
        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            violations.put("firstName", "First name is required");
        }

        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            violations.put("lastName", "Last name is required");
        }

        // Throw exception if there are any validation violations
        if (!violations.isEmpty()) {
            ValidationException exception = new ValidationException("User validation failed");
            violations.forEach(exception::addViolation);
            throw exception;
        }
    }

    /**
     * Check if a user is valid without throwing an exception.
     *
     * @param object The object to validate (should be a User)
     * @return true if the user is valid, false otherwise
     */
    @Override
    public boolean isValid(Object object) {
        try {
            validate(object);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }

    /**
     * Validate a username and throw a ValidationException if validation fails.
     *
     * @param username The username to validate
     * @throws ValidationException if the username is invalid
     */
    public void validateUsername(String username) {
        Map<String, String> violations = new HashMap<>();

        if (username == null || username.trim().isEmpty()) {
            violations.put("username", "Username is required");
        } else {
            if (username.length() < USERNAME_MIN_LENGTH) {
                violations.put("username", "Username must be at least " + USERNAME_MIN_LENGTH + " characters long");
            }
            
            if (username.length() > USERNAME_MAX_LENGTH) {
                violations.put("username", "Username cannot be longer than " + USERNAME_MAX_LENGTH + " characters");
            }
            
            if (!USERNAME_PATTERN.matcher(username).matches()) {
                violations.put("username", "Username can only contain letters, numbers, underscores, and hyphens");
            }
        }

        // FIXME: Add check for username uniqueness when repository access is available

        if (!violations.isEmpty()) {
            ValidationException exception = new ValidationException("Username validation failed");
            violations.forEach(exception::addViolation);
            throw exception;
        }
    }
    
    /**
     * Validates that all required roles for users are present.
     * 
     * @param user The user to validate roles for
     * @throws ValidationException if role validation fails
     */
    private void validateRoles(User user) {
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            ValidationException exception = new ValidationException("Role validation failed");
            exception.addViolation("roles", "User must have at least one role");
            throw exception;
        }
        
        // TODO: Add validation for specific role requirements when business rules are defined
    }
}