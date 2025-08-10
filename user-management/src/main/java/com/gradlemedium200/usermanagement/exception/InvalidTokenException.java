package com.gradlemedium200.usermanagement.exception;

/**
 * Exception thrown when a token validation fails or a token is invalid.
 * This applies to both access tokens and refresh tokens.
 */
public class InvalidTokenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs an InvalidTokenException with no detail message.
     */
    public InvalidTokenException() {
        super();
    }

    /**
     * Constructs an InvalidTokenException with the specified detail message.
     *
     * @param message the detail message
     */
    public InvalidTokenException(String message) {
        super(message);
    }

    /**
     * Constructs an InvalidTokenException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause
     */
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an InvalidTokenException with the specified cause.
     *
     * @param cause the cause
     */
    public InvalidTokenException(Throwable cause) {
        super(cause);
    }
}