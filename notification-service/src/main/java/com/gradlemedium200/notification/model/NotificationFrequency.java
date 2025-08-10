package com.gradlemedium200.notification.model;

/**
 * Enum representing the frequency at which a user wants to receive non-urgent notifications.
 * This helps to reduce notification fatigue by batching notifications based on user preference.
 */
public enum NotificationFrequency {
    /**
     * Deliver notifications as soon as they are generated
     */
    IMMEDIATE,
    
    /**
     * Batch notifications and deliver them once per day
     */
    DAILY_DIGEST,
    
    /**
     * Batch notifications and deliver them once per week
     */
    WEEKLY_DIGEST
}