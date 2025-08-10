package com.gradlemedium200.usermanagement.exception;

/**
 * Exception thrown when authentication fails due to invalid credentials
 * or other authentication-related errors.
 */
public class AuthenticationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs an AuthenticationException with no detail message.
     */
    public AuthenticationException() {
        super();
    }

    /**
     * Constructs an AuthenticationException with the specified detail message.
     *
     * @param message the detail message
     */
    public AuthenticationException(String message) {
        super(message);
    }

    /**
     * Constructs an AuthenticationException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an AuthenticationException with the specified cause.
     *
     * @param cause the cause
     */
    public AuthenticationException(Throwable cause) {
        super(cause);
    }
}