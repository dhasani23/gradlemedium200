package com.gradlemedium200.notification.model;

/**
 * Enumeration representing the possible states of a notification message.
 * Used to track the delivery lifecycle of a notification.
 */
public enum NotificationStatus {
    /**
     * Notification is created but not yet sent
     */
    PENDING,
    
    /**
     * Notification has been sent through the chosen channel
     */
    SENT,
    
    /**
     * Notification delivery failed
     */
    FAILED,
    
    /**
     * Notification has been successfully delivered to the recipient
     */
    DELIVERED
}