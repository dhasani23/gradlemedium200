package com.gradlemedium200.webapi.controller;

/**
 * Base interface for all API controllers to ensure consistent API structure and behavior
 */
public interface ApiController {
    
    /**
     * Get the API version supported by this controller
     * 
     * @return The API version string
     */
    String getApiVersion();
    
    /**
     * Get the base request path for this controller
     * 
     * @return The base path string
     */
    String getBasePath();
}