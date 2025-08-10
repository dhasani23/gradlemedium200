package com.gradlemedium200.webapi.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized error response object that provides a consistent structure
 * for all API error responses.
 */
public class ErrorResponse {
    
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;

    /**
     * Default constructor
     */
    public ErrorResponse() {
    }

    /**
     * Parameterized constructor
     * 
     * @param timestamp when the error occurred
     * @param status HTTP status code
     * @param error error type
     * @param message error message
     * @param path request path where the error occurred
     */
    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    /**
     * Get the timestamp when the error occurred
     * 
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Set the timestamp when the error occurred
     * 
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Get the HTTP status code
     * 
     * @return the status code
     */
    public int getStatus() {
        return status;
    }

    /**
     * Set the HTTP status code
     * 
     * @param status the status code to set
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * Get the error type
     * 
     * @return the error type
     */
    public String getError() {
        return error;
    }

    /**
     * Set the error type
     * 
     * @param error the error type to set
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Get the error message
     * 
     * @return the error message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set the error message
     * 
     * @param message the error message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Get the request path where the error occurred
     * 
     * @return the path
     */
    public String getPath() {
        return path;
    }

    /**
     * Set the request path where the error occurred
     * 
     * @param path the path to set
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Get validation errors map for validation failures
     * 
     * @return map of field names to error messages
     */
    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    /**
     * Set validation errors map
     * 
     * @param validationErrors map of field names to error messages
     */
    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }

    @Override
    public String toString() {
        return "ErrorResponse{" +
                "timestamp=" + timestamp +
                ", status=" + status +
                ", error='" + error + '\'' +
                ", message='" + message + '\'' +
                ", path='" + path + '\'' +
                ", validationErrors=" + validationErrors +
                '}';
    }
}