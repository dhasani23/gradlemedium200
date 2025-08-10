package com.gradlemedium200.notification.channel.impl;

import com.gradlemedium200.notification.channel.NotificationChannel;
import com.gradlemedium200.notification.config.SmsConfig;
import com.gradlemedium200.notification.model.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * SMS-specific notification channel implementation that sends notifications via SMS.
 * This class handles the details of formatting SMS messages and communicating with
 * the SMS service provider's API.
 */
@Service
public class SmsNotificationChannel implements NotificationChannel {
    
    private static final Logger logger = LoggerFactory.getLogger(SmsNotificationChannel.class);
    private static final String CHANNEL_TYPE = "SMS";
    private static final int SMS_LENGTH_LIMIT = 160; // Standard SMS length limit
    
    private final RestTemplate smsClient;
    private final SmsConfig smsConfig;
    private final RetryTemplate retryTemplate;
    
    /**
     * Creates a new SMS notification channel with the necessary dependencies.
     *
     * @param smsClient RestTemplate configured for SMS API communication
     * @param smsConfig Configuration for SMS sending
     * @param retryTemplate Template for retry logic on failed SMS delivery
     */
    @Autowired
    public SmsNotificationChannel(RestTemplate smsClient, SmsConfig smsConfig, RetryTemplate retryTemplate) {
        this.smsClient = smsClient;
        this.smsConfig = smsConfig;
        this.retryTemplate = retryTemplate;
    }
    
    /**
     * Sends a notification as an SMS using the configured SMS service provider.
     * Implements retry logic for failed delivery attempts.
     *
     * @param message The notification message to send
     * @return true if the SMS was sent successfully, false otherwise
     */
    @Override
    public boolean send(NotificationMessage message) {
        if (!supportsMessage(message)) {
            logger.warn("Attempted to send non-SMS message through SMS channel: {}", message.getId());
            return false;
        }
        
        try {
            String formattedContent = formatMessage(message);
            HttpEntity<Map<String, Object>> requestEntity = buildSmsRequest(message, formattedContent);
            
            // Use retry template to handle transient failures
            ResponseEntity<Map> response = retryTemplate.execute(context -> {
                // Log retry attempts
                if (context.getRetryCount() > 0) {
                    logger.info("Retry attempt {} for SMS message ID: {}", 
                                context.getRetryCount(), message.getId());
                }
                
                return smsClient.postForEntity(
                    smsConfig.getProviderUrl(),
                    requestEntity,
                    Map.class
                );
            });
            
            if (response.getStatusCode().is2xxSuccessful()) {
                // Check for API-specific success indicators in response body
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && responseBody.containsKey("success") && 
                    Boolean.TRUE.equals(responseBody.get("success"))) {
                    
                    logger.info("SMS sent successfully to recipient: {}", message.getRecipientId());
                    message.markAsSent();
                    
                    // Store the provider's message ID if available
                    if (responseBody.containsKey("messageId")) {
                        message.addMetadata("smsProviderMessageId", responseBody.get("messageId"));
                    }
                    
                    return true;
                }
            }
            
            // If we got here, the SMS API returned a non-success response
            logger.error("SMS API returned unsuccessful response for message ID: {}", message.getId());
            message.markAsFailed("SMS provider returned unsuccessful response");
            return false;
            
        } catch (RestClientException e) {
            logger.error("Failed to send SMS notification", e);
            message.markAsFailed("SMS delivery failed: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during SMS notification delivery", e);
            message.markAsFailed("Unexpected error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Returns 'SMS' as the channel type identifier.
     *
     * @return String "SMS" as the channel type
     */
    @Override
    public String getChannelType() {
        return CHANNEL_TYPE;
    }
    
    /**
     * Checks if the message is intended for the SMS channel by examining its channel type.
     *
     * @param message The notification message to check
     * @return true if the message is for SMS channel, false otherwise
     */
    @Override
    public boolean supportsMessage(NotificationMessage message) {
        return message != null && CHANNEL_TYPE.equalsIgnoreCase(message.getChannelType());
    }
    
    /**
     * Formats the notification message for SMS delivery.
     * Handles truncation to meet SMS character limits and removes HTML formatting.
     *
     * @param message The notification message to format
     * @return String representation of the formatted message
     * @throws IllegalArgumentException if the message content is empty
     */
    @Override
    public String formatMessage(NotificationMessage message) {
        if (message == null || message.getContent() == null || message.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty for SMS delivery");
        }
        
        // Start with the subject if available
        StringBuilder smsText = new StringBuilder();
        if (message.getSubject() != null && !message.getSubject().trim().isEmpty()) {
            smsText.append(message.getSubject()).append(": ");
        }
        
        // Add the main content
        String content = message.getContent();
        
        // Remove any HTML tags if present
        content = content.replaceAll("<[^>]*>", "");
        
        smsText.append(content);
        
        // Check if we need to truncate the message
        String finalText = smsText.toString();
        if (finalText.length() > SMS_LENGTH_LIMIT) {
            // Truncate and add ellipsis
            finalText = finalText.substring(0, SMS_LENGTH_LIMIT - 3) + "...";
            
            // Add metadata to indicate the message was truncated
            message.addMetadata("truncated", true);
            logger.debug("SMS message truncated from {} to {} characters", 
                        smsText.length(), finalText.length());
        }
        
        return finalText;
    }
    
    /**
     * Builds an HTTP request for the SMS API with appropriate headers and payload.
     *
     * @param message The notification message being sent
     * @param formattedContent The formatted SMS content
     * @return HttpEntity containing the request headers and body
     */
    public HttpEntity<Map<String, Object>> buildSmsRequest(NotificationMessage message, String formattedContent) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + smsConfig.getApiKey());
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("message", formattedContent);
        
        // Get phone number from metadata or directly from user ID
        String phoneNumber = message.getMetadataValue("phoneNumber", String.class);
        if (phoneNumber == null) {
            // In a real implementation, we would look up the user's phone number
            // using the recipientId. For now, we'll use a placeholder.
            // FIXME: Implement proper recipient phone number lookup
            phoneNumber = "recipient-" + message.getRecipientId();
        }
        
        requestBody.put("to", phoneNumber);
        requestBody.put("from", smsConfig.getSenderId());
        
        // Add message priority if applicable
        if (message.getPriority() != null) {
            requestBody.put("priority", message.getPriority().toString());
        }
        
        // TODO: Add support for delivery receipt webhooks
        
        return new HttpEntity<>(requestBody, headers);
    }
}