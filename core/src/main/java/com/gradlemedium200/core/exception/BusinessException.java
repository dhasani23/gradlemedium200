package com.gradlemedium200.core.exception;

/**
 * Exception thrown when a business rule is violated.
 * <p>
 * This exception is used to represent errors that occur due to business rule
 * violations within the application. Each business exception can have an associated
 * error code to provide more specific information about the error.
 * </p>
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Error code associated with this business exception.
     * This code can be used to identify the specific business rule that was violated.
     */
    private String errorCode;
    
    /**
     * Constructs a new BusinessException with the specified detail message.
     * 
     * @param message the detail message (which is saved for later retrieval by the {@link #getMessage()} method)
     */
    public BusinessException(String message) {
        super(message);
        // FIXME: Consider setting a default error code when none is provided
    }
    
    /**
     * Constructs a new BusinessException with the specified detail message and error code.
     * 
     * @param message the detail message (which is saved for later retrieval by the {@link #getMessage()} method)
     * @param errorCode the error code associated with this business exception
     */
    public BusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    /**
     * Returns the error code associated with this business exception.
     * 
     * @return the error code, may be null if not set
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getName());
        if (errorCode != null && !errorCode.isEmpty()) {
            sb.append(" [").append(errorCode).append("]");
        }
        
        String message = getLocalizedMessage();
        if (message != null) {
            sb.append(": ").append(message);
        }
        
        return sb.toString();
    }
    
    // TODO: Consider adding a method to set the error code after exception creation
    // TODO: Consider adding constructors that accept a cause parameter
}