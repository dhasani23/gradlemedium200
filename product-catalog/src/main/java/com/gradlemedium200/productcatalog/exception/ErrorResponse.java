package com.gradlemedium200.productcatalog.exception;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Standard error response structure for REST API error handling.
 * This class represents the JSON structure returned to clients when an error occurs.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
public class ErrorResponse {
    private Date timestamp;
    private String message;
    private String details;
    private int status;
    private String path;
    private List<String> errors = new ArrayList<>();

    /**
     * Default constructor for serialization libraries.
     */
    public ErrorResponse() {
        this.timestamp = new Date();
    }

    /**
     * Constructs a new ErrorResponse with basic error information.
     * 
     * @param message The main error message
     * @param details Additional details about the error
     * @param status The HTTP status code
     * @param path The request path that caused the error
     */
    public ErrorResponse(String message, String details, int status, String path) {
        this.timestamp = new Date();
        this.message = message;
        this.details = details;
        this.status = status;
        this.path = path;
    }

    /**
     * Gets the timestamp when the error occurred.
     * 
     * @return The timestamp as a Date object
     */
    public Date getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp when the error occurred.
     * 
     * @param timestamp The timestamp to set
     */
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the main error message.
     * 
     * @return The main error message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the main error message.
     * 
     * @param message The message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets additional details about the error.
     * 
     * @return Additional error details
     */
    public String getDetails() {
        return details;
    }

    /**
     * Sets additional details about the error.
     * 
     * @param details The details to set
     */
    public void setDetails(String details) {
        this.details = details;
    }

    /**
     * Gets the HTTP status code associated with the error.
     * 
     * @return The HTTP status code
     */
    public int getStatus() {
        return status;
    }

    /**
     * Sets the HTTP status code associated with the error.
     * 
     * @param status The HTTP status code to set
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * Gets the request path that caused the error.
     * 
     * @return The request path
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the request path that caused the error.
     * 
     * @param path The request path to set
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Gets the list of validation errors or additional error messages.
     * 
     * @return List of error messages
     */
    public List<String> getErrors() {
        return errors;
    }

    /**
     * Sets the list of validation errors or additional error messages.
     * 
     * @param errors The list of errors to set
     */
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
    
    /**
     * Adds a single error to the list of errors.
     * 
     * @param error The error message to add
     */
    public void addError(String error) {
        this.errors.add(error);
    }

    // TODO: Add methods to format the error response for specific types of exceptions
    
    // FIXME: Consider adding support for nested error objects for more complex validation scenarios
    
    @Override
    public String toString() {
        return "ErrorResponse{" +
                "timestamp=" + timestamp +
                ", message='" + message + '\'' +
                ", details='" + details + '\'' +
                ", status=" + status +
                ", path='" + path + '\'' +
                ", errors=" + errors +
                '}';
    }
}