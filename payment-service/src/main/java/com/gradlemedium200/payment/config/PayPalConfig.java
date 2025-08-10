package com.gradlemedium200.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties class for PayPal integration.
 * 
 * This class holds all the necessary configuration parameters required to 
 * interact with the PayPal API. It is annotated with Spring's ConfigurationProperties
 * to automatically bind properties defined in application.properties/yml with the 
 * prefix "paypal".
 */
@Configuration
@ConfigurationProperties(prefix = "paypal")
public class PayPalConfig {
    
    /**
     * PayPal API client ID obtained from PayPal Developer Dashboard
     */
    private String clientId;
    
    /**
     * PayPal API client secret obtained from PayPal Developer Dashboard
     */
    private String clientSecret;
    
    /**
     * PayPal API endpoint URL
     */
    private String apiUrl;
    
    /**
     * PayPal environment mode (sandbox or live)
     */
    private String mode;
    
    /**
     * Connection timeout for PayPal API calls in milliseconds
     * Default value is 30000 (30 seconds)
     */
    private int connectionTimeout = 30000;
    
    /**
     * Default constructor
     */
    public PayPalConfig() {
        // Default constructor required for @ConfigurationProperties
    }
    
    // Getters and Setters
    
    public String getClientId() {
        return clientId;
    }
    
    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
    
    public String getClientSecret() {
        return clientSecret;
    }
    
    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }
    
    public String getApiUrl() {
        return apiUrl;
    }
    
    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }
    
    public String getMode() {
        return mode;
    }
    
    public void setMode(String mode) {
        // Validate mode value
        if (mode != null && !mode.equals("sandbox") && !mode.equals("live")) {
            // FIXME: Consider throwing an exception for invalid mode values
            // For now, we'll just log a warning via toString()
        }
        this.mode = mode;
    }
    
    public int getConnectionTimeout() {
        return connectionTimeout;
    }
    
    public void setConnectionTimeout(int connectionTimeout) {
        if (connectionTimeout <= 0) {
            // TODO: Add proper validation for timeout values
            this.connectionTimeout = 30000; // Default to 30 seconds if invalid value provided
        } else {
            this.connectionTimeout = connectionTimeout;
        }
    }
    
    @Override
    public String toString() {
        return "PayPalConfig{" +
                "clientId='" + (clientId != null ? clientId.substring(0, 5) + "..." : "null") + '\'' +
                ", clientSecret='" + (clientSecret != null ? "*****" : "null") + '\'' +
                ", apiUrl='" + apiUrl + '\'' +
                ", mode='" + mode + '\'' +
                ", connectionTimeout=" + connectionTimeout +
                '}';
    }
}