package com.gradlemedium200.ordermanagement.exception;

/**
 * Exception thrown when trying to checkout with an empty cart.
 * This exception is typically thrown during the order checkout process
 * when the system detects that a user is attempting to finalize an order
 * with no items in their shopping cart.
 */
public class EmptyCartException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Default constructor for EmptyCartException.
     * Creates an exception with a default message.
     */
    public EmptyCartException() {
        super("Cannot checkout with an empty cart");
    }

    /**
     * Constructor with a custom message.
     *
     * @param message the detail message explaining the reason for the exception
     */
    public EmptyCartException(String message) {
        super(message);
    }
    
    // FIXME: Consider adding additional constructors that accept cause parameter
    // TODO: Add specific cart information to exception details when available
}