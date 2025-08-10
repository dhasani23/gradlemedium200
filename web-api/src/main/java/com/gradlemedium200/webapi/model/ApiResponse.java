package com.gradlemedium200.webapi.model;

import java.util.Map;

/**
 * Standard response model for all API endpoints that ensures consistent response structure
 */
public class ApiResponse {

    private String status;
    private String message;
    private Object data;
    private Long timestamp;

    /**
     * Default constructor
     */
    public ApiResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Constructor with all fields
     *
     * @param status The response status (success/error)
     * @param message The response message
     * @param data The response payload data
     * @param timestamp The response timestamp
     */
    public ApiResponse(String status, String message, Object data, Long timestamp) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
    }

    /**
     * Create a success response with a message and data
     *
     * @param message The success message
     * @param data The response payload data
     * @return A new ApiResponse instance
     */
    public static ApiResponse success(String message, Object data) {
        return new ApiResponse("success", message, data, System.currentTimeMillis());
    }

    /**
     * Create a success response with just a message
     *
     * @param message The success message
     * @return A new ApiResponse instance
     */
    public static ApiResponse success(String message) {
        return new ApiResponse("success", message, null, System.currentTimeMillis());
    }

    /**
     * Create an error response with a message
     *
     * @param message The error message
     * @return A new ApiResponse instance
     */
    public static ApiResponse error(String message) {
        return new ApiResponse("error", message, null, System.currentTimeMillis());
    }

    /**
     * Create an error response with a message and data
     *
     * @param message The error message
     * @param data Additional error data
     * @return A new ApiResponse instance
     */
    public static ApiResponse error(String message, Object data) {
        return new ApiResponse("error", message, data, System.currentTimeMillis());
    }

    /**
     * Get the response status
     *
     * @return The response status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Set the response status
     *
     * @param status The response status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Get the response message
     *
     * @return The response message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set the response message
     *
     * @param message The response message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Get the response data
     *
     * @return The response data
     */
    public Object getData() {
        return data;
    }

    /**
     * Set the response data
     *
     * @param data The response data
     */
    public void setData(Object data) {
        this.data = data;
    }

    /**
     * Get the response timestamp
     *
     * @return The response timestamp
     */
    public Long getTimestamp() {
        return timestamp;
    }

    /**
     * Set the response timestamp
     *
     * @param timestamp The response timestamp
     */
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}