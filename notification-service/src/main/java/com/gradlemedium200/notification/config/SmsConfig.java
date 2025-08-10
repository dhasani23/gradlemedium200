package com.gradlemedium200.notification.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.RetryPolicy;
import org.springframework.retry.backoff.FixedBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for SMS notification delivery settings and beans.
 * Provides configuration properties and beans for SMS service integration.
 */
@Configuration
public class SmsConfig {

    /**
     * URL for the SMS service provider API
     */
    @Value("${sms.provider.url}")
    private String providerUrl;

    /**
     * API key for authenticating with the SMS service
     */
    @Value("${sms.api.key}")
    private String apiKey;

    /**
     * Sender ID or phone number to appear as the sender
     */
    @Value("${sms.sender.id}")
    private String senderId;

    /**
     * Maximum number of retry attempts for failed SMS
     */
    @Value("${sms.max.retries:3}")
    private Integer maxRetries;

    /**
     * Interval between retry attempts in seconds
     */
    @Value("${sms.retry.interval.seconds:5}")
    private Integer retryIntervalSeconds;

    /**
     * Connection timeout for SMS API requests in milliseconds
     */
    @Value("${sms.connection.timeout:5000}")
    private Integer connectionTimeout;

    /**
     * Creates and configures a RestTemplate for SMS API communication.
     * 
     * @return configured RestTemplate with appropriate timeout settings
     */
    @Bean
    public RestTemplate smsClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectionTimeout);
        factory.setReadTimeout(connectionTimeout * 2);
        
        RestTemplate restTemplate = new RestTemplate(factory);
        
        // TODO: Add custom error handlers for SMS service specific responses
        // FIXME: Consider implementing connection pooling for better performance
        
        return restTemplate;
    }

    /**
     * Configures the retry policy for SMS delivery attempts.
     * Creates a retry policy with configurable retry count and interval.
     * 
     * @return RetryPolicy for SMS delivery
     */
    @Bean
    public RetryPolicy smsRetryPolicy() {
        Map<Class<? extends Throwable>, Boolean> retryableExceptions = new HashMap<>();
        retryableExceptions.put(Exception.class, true);
        
        // Configure retry policy with the specified maximum retries
        SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy(
                maxRetries, 
                retryableExceptions,
                true);
        
        // TODO: Implement more granular exception handling for different types of SMS failures
        return retryPolicy;
    }
    
    /**
     * Creates a RetryTemplate with the SMS retry policy and backoff settings.
     * This is a utility bean that combines the retry policy with appropriate backoff strategy.
     * 
     * @return configured RetryTemplate for SMS operations
     */
    @Bean
    public RetryTemplate smsRetryTemplate() {
        RetryTemplate retryTemplate = new RetryTemplate();
        
        // Set the retry policy
        retryTemplate.setRetryPolicy(smsRetryPolicy());
        
        // Configure backoff policy with the specified interval
        FixedBackOffPolicy backOffPolicy = new FixedBackOffPolicy();
        backOffPolicy.setBackOffPeriod(retryIntervalSeconds * 1000L);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        
        return retryTemplate;
    }

    // Getters and setters

    public String getProviderUrl() {
        return providerUrl;
    }

    public void setProviderUrl(String providerUrl) {
        this.providerUrl = providerUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public Integer getRetryIntervalSeconds() {
        return retryIntervalSeconds;
    }

    public void setRetryIntervalSeconds(Integer retryIntervalSeconds) {
        this.retryIntervalSeconds = retryIntervalSeconds;
    }

    public Integer getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(Integer connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }
}