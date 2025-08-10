package com.gradlemedium200.ordermanagement.exception;

/**
 * Exception thrown when an order cannot be found in the system.
 * This exception is typically thrown during order lookup operations
 * when an order with the specified ID doesn't exist in the database.
 */
public class OrderNotFoundException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructs an OrderNotFoundException with a default message
     * that includes the order ID that was not found.
     * 
     * @param orderId the ID of the order that was not found
     */
    public OrderNotFoundException(Long orderId) {
        super("Order not found with ID: " + orderId);
        
        // TODO: Consider adding logging of not found order IDs for analytics
    }
    
    /**
     * Constructs an OrderNotFoundException with a custom message.
     * 
     * @param message the detail message
     */
    public OrderNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs an OrderNotFoundException with a custom message.
     * 
     * @param message the detail message
     */
    public OrderNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructs an OrderNotFoundException with the specified cause.
     * 
     * @param cause the cause of the exception
     */
    public OrderNotFoundException(Throwable cause) {
        super(cause);
    }
}