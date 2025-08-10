package com.gradlemedium200.webapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the web API module.
 * Centralizes API-specific configuration properties.
 */
@ConfigurationProperties(prefix = "api")
public class ApiProperties {

    /**
     * Default page size for paginated responses
     */
    private int defaultPageSize = 20;
    
    /**
     * Maximum page size allowed for paginated responses
     */
    private int maxPageSize = 100;
    
    /**
     * API version
     */
    private String apiVersion = "v1";
    
    /**
     * Whether rate limiting is enabled
     */
    private boolean rateLimitEnabled = true;
    
    /**
     * Maximum number of requests allowed per time window
     */
    private int rateLimitRequests = 100;
    
    /**
     * Rate limiting time window in minutes
     */
    private int rateLimitTimeWindowMinutes = 60;
    
    /**
     * Base URL for the API
     */
    private String baseUrl = "http://localhost:8080";
    
    /**
     * Documentation URL
     */
    private String docsUrl = "http://localhost:8080/docs";

    // Getters and setters

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public void setDefaultPageSize(int defaultPageSize) {
        this.defaultPageSize = defaultPageSize;
    }

    public int getMaxPageSize() {
        return maxPageSize;
    }

    public void setMaxPageSize(int maxPageSize) {
        this.maxPageSize = maxPageSize;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public boolean isRateLimitEnabled() {
        return rateLimitEnabled;
    }

    public void setRateLimitEnabled(boolean rateLimitEnabled) {
        this.rateLimitEnabled = rateLimitEnabled;
    }

    public int getRateLimitRequests() {
        return rateLimitRequests;
    }

    public void setRateLimitRequests(int rateLimitRequests) {
        this.rateLimitRequests = rateLimitRequests;
    }

    public int getRateLimitTimeWindowMinutes() {
        return rateLimitTimeWindowMinutes;
    }

    public void setRateLimitTimeWindowMinutes(int rateLimitTimeWindowMinutes) {
        this.rateLimitTimeWindowMinutes = rateLimitTimeWindowMinutes;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getDocsUrl() {
        return docsUrl;
    }

    public void setDocsUrl(String docsUrl) {
        this.docsUrl = docsUrl;
    }
}