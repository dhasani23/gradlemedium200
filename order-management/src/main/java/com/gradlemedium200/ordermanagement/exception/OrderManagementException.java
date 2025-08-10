package com.gradlemedium200.ordermanagement.exception;

/**
 * Custom exception class for order management related errors.
 * This exception is thrown when there are issues related to order processing,
 * validation, or other order management operations.
 */
public class OrderManagementException extends RuntimeException {
    
    /**
     * The error code associated with this exception
     */
    private final String errorCode;
    
    /**
     * Default constructor with no error code
     * 
     * @param message The error message
     */
    public OrderManagementException(String message) {
        super(message);
        // Default error code when not specified
        this.errorCode = "ORD-UNKNOWN";
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message The error message
     * @param cause The cause of this exception
     */
    public OrderManagementException(String message, Throwable cause) {
        super(message, cause);
        // Default error code when not specified
        this.errorCode = "ORD-UNKNOWN";
    }
    
    /**
     * Constructor with message and specific error code
     * 
     * @param message The error message
     * @param errorCode The specific error code for this exception
     */
    public OrderManagementException(String message, String errorCode) {
        super(message);
        
        // FIXME: Add validation for error code format
        this.errorCode = errorCode != null ? errorCode : "ORD-UNKNOWN";
    }
    
    /**
     * Returns the error code associated with this exception
     * 
     * @return The error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Returns a string representation of this exception including the error code
     * 
     * @return A string containing the exception message and error code
     */
    @Override
    public String toString() {
        return super.toString() + " [Error Code: " + errorCode + "]";
    }
    
    // TODO: Add factory methods for creating common order management exceptions
    // TODO: Consider adding error severity levels in the future
}