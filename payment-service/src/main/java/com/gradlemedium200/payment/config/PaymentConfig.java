package com.gradlemedium200.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for payment service settings.
 * This class holds configurable properties related to payment processing,
 * retry mechanisms, timeouts, and default payment values.
 */
@Configuration
@ConfigurationProperties(prefix = "payment")
public class PaymentConfig {

    /**
     * Number of times to retry failed payments before giving up
     */
    private int retryCount = 3;
    
    /**
     * Delay between retry attempts in milliseconds
     */
    private long retryDelayMs = 5000;
    
    /**
     * Default currency code to use if not specified in the payment request
     */
    private String defaultCurrency = "USD";
    
    /**
     * Payment processing timeout in seconds
     */
    private int paymentTimeout = 30;
    
    /**
     * Default payment gateway to use if not determined from payment method
     * This is used as a fallback when automatic gateway selection fails
     */
    private String defaultGateway = "stripe";
    
    // Getters and setters
    
    public int getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(int retryCount) {
        // Validate to ensure retry count is within reasonable bounds
        if (retryCount < 0) {
            // FIXME: Consider throwing an IllegalArgumentException instead of silently capping
            this.retryCount = 0;
        } else if (retryCount > 10) {
            // Too many retries could cause excessive load
            // TODO: Make this upper limit configurable via a system property
            this.retryCount = 10;
        } else {
            this.retryCount = retryCount;
        }
    }
    
    public long getRetryDelayMs() {
        return retryDelayMs;
    }
    
    public void setRetryDelayMs(long retryDelayMs) {
        // Validate retry delay to prevent extreme values
        if (retryDelayMs < 100) {
            // Minimum retry delay to prevent rapid retry storms
            this.retryDelayMs = 100;
        } else if (retryDelayMs > 60000) {
            // Maximum one minute delay between retries
            // TODO: Consider making this upper bound configurable
            this.retryDelayMs = 60000;
        } else {
            this.retryDelayMs = retryDelayMs;
        }
    }
    
    public String getDefaultCurrency() {
        return defaultCurrency;
    }
    
    public void setDefaultCurrency(String defaultCurrency) {
        // Basic validation for currency code format
        if (defaultCurrency != null && defaultCurrency.length() == 3) {
            this.defaultCurrency = defaultCurrency.toUpperCase();
        } else {
            // FIXME: Handle invalid currency codes more gracefully
            // For now, keep the existing default if provided value is invalid
        }
    }
    
    public int getPaymentTimeout() {
        return paymentTimeout;
    }
    
    public void setPaymentTimeout(int paymentTimeout) {
        // Validate timeout value
        if (paymentTimeout < 5) {
            // Minimum timeout to allow processing to complete
            this.paymentTimeout = 5;
        } else if (paymentTimeout > 300) {
            // Maximum timeout of 5 minutes
            this.paymentTimeout = 300;
        } else {
            this.paymentTimeout = paymentTimeout;
        }
    }
    
    public String getDefaultGateway() {
        return defaultGateway;
    }
    
    public void setDefaultGateway(String defaultGateway) {
        // List of supported gateways
        // TODO: Consider making this list configurable or dynamic based on registered gateways
        if (defaultGateway != null && 
            (defaultGateway.equalsIgnoreCase("stripe") || 
             defaultGateway.equalsIgnoreCase("paypal") || 
             defaultGateway.equalsIgnoreCase("braintree"))) {
            this.defaultGateway = defaultGateway.toLowerCase();
        } else {
            // Invalid gateway specified, keeping default
            // TODO: Log a warning when an invalid gateway is specified
        }
    }
    
    /**
     * Returns the retry delay in seconds for more readable configuration
     * 
     * @return retry delay in seconds
     */
    public double getRetryDelaySeconds() {
        return this.retryDelayMs / 1000.0;
    }
    
    /**
     * Determines if retry is enabled based on retry count
     * 
     * @return true if retry is enabled (count > 0), false otherwise
     */
    public boolean isRetryEnabled() {
        return this.retryCount > 0;
    }
    
    @Override
    public String toString() {
        return "PaymentConfig{" +
                "retryCount=" + retryCount +
                ", retryDelayMs=" + retryDelayMs +
                ", defaultCurrency='" + defaultCurrency + '\'' +
                ", paymentTimeout=" + paymentTimeout +
                ", defaultGateway='" + defaultGateway + '\'' +
                '}';
    }
}