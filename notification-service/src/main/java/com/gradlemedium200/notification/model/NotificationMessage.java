package com.gradlemedium200.notification.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a notification message that can be enqueued and processed
 * for delivery to end-users or external systems.
 */
public class NotificationMessage {

    private String id;
    private String recipientId;
    private String subject;
    private String content;
    private String type;
    private String channelType; // Added channel type field
    private NotificationPriority priority = NotificationPriority.MEDIUM; // Added priority field with default
    private NotificationStatus status;
    private int retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime lastAttempt;
    private String failureReason; // Added failure reason field
    private Map<String, Object> metadata;
    
    public NotificationMessage() {
        this.id = UUID.randomUUID().toString();
        this.retryCount = 0;
        this.createdAt = LocalDateTime.now();
        this.metadata = new HashMap<>();
        this.status = NotificationStatus.PENDING; // Default status
    }
    
    public NotificationMessage(String recipientId, String subject, String content, String type) {
        this();
        this.recipientId = recipientId;
        this.subject = subject;
        this.content = content;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    /**
     * Get the notification channel type (e.g., EMAIL, SMS, IN_APP)
     * 
     * @return The channel type for this notification
     */
    public String getChannelType() {
        return channelType;
    }

    /**
     * Set the notification channel type
     * 
     * @param channelType The channel type for this notification
     */
    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    /**
     * Get the notification priority
     * 
     * @return The priority level of this notification
     */
    public NotificationPriority getPriority() {
        return priority;
    }

    /**
     * Set the notification priority
     * 
     * @param priority The priority level to set
     */
    public void setPriority(NotificationPriority priority) {
        this.priority = priority;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getLastAttempt() {
        return lastAttempt;
    }

    public void setLastAttempt(LocalDateTime lastAttempt) {
        this.lastAttempt = lastAttempt;
        this.updatedAt = LocalDateTime.now();
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    public void addMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = new HashMap<>();
        }
        this.metadata.put(key, value);
    }
    
    /**
     * Get a typed value from the metadata map
     * 
     * @param key The metadata key
     * @param clazz The expected class of the value
     * @return The typed value, or null if not found
     */
    public <T> T getMetadataValue(String key, Class<T> clazz) {
        if (metadata != null && metadata.containsKey(key)) {
            Object value = metadata.get(key);
            if (clazz.isInstance(value)) {
                return clazz.cast(value);
            }
        }
        return null;
    }
    
    /**
     * Mark the notification as sent
     */
    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.updatedAt = LocalDateTime.now();
        this.lastAttempt = LocalDateTime.now();
    }
    
    /**
     * Mark the notification as delivered
     */
    public void markAsDelivered() {
        this.status = NotificationStatus.DELIVERED;
        this.updatedAt = LocalDateTime.now();
        this.deliveredAt = LocalDateTime.now();
    }
    
    /**
     * Mark the notification as failed with a reason
     * 
     * @param reason The reason for the failure
     */
    public void markAsFailed(String reason) {
        this.status = NotificationStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
        this.lastAttempt = LocalDateTime.now();
        this.failureReason = reason;
    }

    /**
     * Get the failure reason if any
     * 
     * @return The failure reason, or null if not failed
     */
    public String getFailureReason() {
        return failureReason;
    }

    /**
     * Set the failure reason
     * 
     * @param failureReason The reason for failure
     */
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    @Override
    public String toString() {
        return "NotificationMessage{" +
                "id='" + id + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", subject='" + subject + '\'' +
                ", type='" + type + '\'' +
                ", channelType='" + channelType + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", retryCount=" + retryCount +
                '}';
    }
}