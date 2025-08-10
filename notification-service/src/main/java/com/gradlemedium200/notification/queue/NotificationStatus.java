package com.gradlemedium200.notification.queue;

/**
 * Enumeration representing the possible states of a notification in the system.
 */
public enum NotificationStatus {
    /**
     * Notification has been added to the queue and is waiting to be processed
     */
    QUEUED,
    
    /**
     * Notification is currently being processed
     */
    PROCESSING,
    
    /**
     * Notification was successfully delivered
     */
    DELIVERED,
    
    /**
     * Notification delivery failed but may be retried
     */
    FAILED,
    
    /**
     * Notification delivery has failed and will not be retried
     */
    PERMANENTLY_FAILED,
    
    /**
     * Notification was cancelled before delivery
     */
    CANCELLED
}