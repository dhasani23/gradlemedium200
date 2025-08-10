package com.gradlemedium200.notification.model;

/**
 * Enumeration representing the priority levels of a notification message.
 * Used to determine the urgency and processing order of notifications.
 */
public enum NotificationPriority {
    /**
     * High priority notifications that should be delivered as soon as possible
     */
    HIGH,
    
    /**
     * Medium priority notifications with standard delivery requirements
     */
    MEDIUM,
    
    /**
     * Low priority notifications that can be delivered with lower urgency
     */
    LOW
}