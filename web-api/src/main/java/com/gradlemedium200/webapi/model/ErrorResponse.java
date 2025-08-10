package com.gradlemedium200.webapi.model;

/**
 * Error response model for API error handling with details about the error.
 * This class is used to provide standardized error responses across the API.
 */
public class ErrorResponse {
    
    // HTTP status code of the error
    private int status;
    
    // Type of the error
    private String error;
    
    // Detailed error message
    private String message;
    
    // Request path that caused the error
    private String path;
    
    // Timestamp when the error occurred (in milliseconds since epoch)
    private Long timestamp;
    
    /**
     * Default constructor.
     * Initializes the timestamp to the current time.
     */
    public ErrorResponse() {
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * Constructor with all fields.
     * 
     * @param status HTTP status code
     * @param error Error type
     * @param message Error message
     * @param path Request path
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * Get the HTTP status code.
     * 
     * @return HTTP status code
     */
    public int getStatus() {
        return status;
    }
    
    /**
     * Set the HTTP status code.
     * 
     * @param status HTTP status code
     */
    public void setStatus(int status) {
        this.status = status;
    }
    
    /**
     * Get the error type.
     * 
     * @return Error type
     */
    public String getError() {
        return error;
    }
    
    /**
     * Set the error type.
     * 
     * @param error Error type
     */
    public void setError(String error) {
        this.error = error;
    }
    
    /**
     * Get the error message.
     * 
     * @return Error message
     */
    public String getMessage() {
        return message;
    }
    
    /**
     * Set the error message.
     * 
     * @param message Error message
     */
    public void setMessage(String message) {
        this.message = message;
    }
    
    /**
     * Get the request path.
     * 
     * @return Request path
     */
    public String getPath() {
        return path;
    }
    
    /**
     * Set the request path.
     * 
     * @param path Request path
     */
    public void setPath(String path) {
        this.path = path;
    }
    
    /**
     * Get the error timestamp.
     * 
     * @return Error timestamp in milliseconds since epoch
     */
    public Long getTimestamp() {
        return timestamp;
    }
    
    /**
     * Set the error timestamp.
     * 
     * @param timestamp Error timestamp in milliseconds since epoch
     */
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    /**
     * Creates string representation of the error response.
     * 
     * @return String representation of ErrorResponse
     */
    @Override
    public String toString() {
        return "ErrorResponse{" +
                "status=" + status +
                ", error='" + error + '\'' +
                ", message='" + message + '\'' +
                ", path='" + path + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
    
    /**
     * Helper method to create a new error response with the current timestamp.
     * 
     * @param status HTTP status code
     * @param error Error type
     * @param message Error message
     * @param path Request path
     * @return New ErrorResponse object
     */
    public static ErrorResponse create(int status, String error, String message, String path) {
        // TODO: Add validation for input parameters
        return new ErrorResponse(status, error, message, path);
    }
}