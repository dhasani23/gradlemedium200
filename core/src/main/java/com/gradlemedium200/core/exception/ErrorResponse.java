package com.gradlemedium200.core.exception;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Standard error response structure for REST APIs
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<String> details = new ArrayList<>();

    /**
     * Default constructor
     */
    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Constructor with basic error information
     *
     * @param status HTTP status code
     * @param error Error type
     * @param message Error message
     * @param path Request path
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    /**
     * Add a detail message to the error response
     *
     * @param detail Detail message
     * @return this ErrorResponse for method chaining
     */
    public ErrorResponse addDetail(String detail) {
        if (detail != null) {
            this.details.add(detail);
        }
        return this;
    }

    /**
     * Add multiple detail messages to the error response
     *
     * @param details List of detail messages
     * @return this ErrorResponse for method chaining
     */
    public ErrorResponse addDetails(List<String> details) {
        if (details != null) {
            this.details.addAll(details);
        }
        return this;
    }

    // Getters and setters
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}