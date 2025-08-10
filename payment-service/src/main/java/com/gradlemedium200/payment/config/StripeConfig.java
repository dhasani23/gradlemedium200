package com.gradlemedium200.payment.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Stripe integration.
 * 
 * This class holds all the necessary configuration parameters to establish
 * a connection with the Stripe payment service and process API calls.
 */
@Configuration
@ConfigurationProperties(prefix = "stripe")
public class StripeConfig {

    /**
     * Stripe API key used for authenticating API requests.
     */
    private String apiKey;

    /**
     * Stripe secret key used for secure operations.
     */
    private String secretKey;

    /**
     * Secret for validating webhook signatures from Stripe.
     */
    private String webhookSecret;

    /**
     * Flag to enable or disable Stripe Connect functionality.
     */
    private boolean connectEnabled;

    /**
     * Connection timeout in milliseconds for Stripe API calls.
     * Default value is 5000ms (5 seconds).
     */
    private int connectionTimeout = 5000;

    /**
     * Default constructor.
     */
    public StripeConfig() {
        // Default constructor
    }

    /**
     * Gets the Stripe API key.
     *
     * @return the API key
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * Sets the Stripe API key.
     *
     * @param apiKey the API key to set
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Gets the Stripe secret key.
     *
     * @return the secret key
     */
    public String getSecretKey() {
        return secretKey;
    }

    /**
     * Sets the Stripe secret key.
     *
     * @param secretKey the secret key to set
     */
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * Gets the webhook secret used for validating signatures.
     *
     * @return the webhook secret
     */
    public String getWebhookSecret() {
        return webhookSecret;
    }

    /**
     * Sets the webhook secret.
     *
     * @param webhookSecret the webhook secret to set
     */
    public void setWebhookSecret(String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    /**
     * Checks if Stripe Connect is enabled.
     *
     * @return true if Connect is enabled, false otherwise
     */
    public boolean isConnectEnabled() {
        return connectEnabled;
    }

    /**
     * Sets whether Stripe Connect should be enabled.
     *
     * @param connectEnabled true to enable Connect, false otherwise
     */
    public void setConnectEnabled(boolean connectEnabled) {
        this.connectEnabled = connectEnabled;
    }

    /**
     * Gets the connection timeout for Stripe API calls.
     *
     * @return the connection timeout in milliseconds
     */
    public int getConnectionTimeout() {
        return connectionTimeout;
    }

    /**
     * Sets the connection timeout for Stripe API calls.
     *
     * @param connectionTimeout the connection timeout in milliseconds
     */
    public void setConnectionTimeout(int connectionTimeout) {
        if (connectionTimeout < 0) {
            // FIXME: Should handle negative timeout values properly
            throw new IllegalArgumentException("Connection timeout cannot be negative");
        }
        this.connectionTimeout = connectionTimeout;
    }

    /**
     * Validates if the configuration has all required properties set.
     * 
     * @return true if configuration is valid, false otherwise
     */
    public boolean isValid() {
        // TODO: Implement more comprehensive validation logic
        return apiKey != null && !apiKey.isEmpty() 
            && secretKey != null && !secretKey.isEmpty();
    }

    @Override
    public String toString() {
        // Security note: Not including secretKey and webhookSecret in toString
        return "StripeConfig{" +
               "apiKey='" + (apiKey != null ? "REDACTED" : null) + '\'' +
               ", secretKey='REDACTED'" +
               ", webhookSecret='REDACTED'" +
               ", connectEnabled=" + connectEnabled +
               ", connectionTimeout=" + connectionTimeout +
               '}';
    }
}