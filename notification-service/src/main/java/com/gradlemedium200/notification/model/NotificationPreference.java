package com.gradlemedium200.notification.model;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Model representing user preferences for notifications including opted-in channels 
 * and frequency settings. This class helps determine how and when notifications 
 * should be delivered to users based on their preferences.
 */
public class NotificationPreference {

    private Long id;
    private Long userId;
    private boolean emailEnabled;
    private boolean smsEnabled;
    private boolean inAppEnabled;
    private Map<String, Set<String>> notificationTypes;
    private NotificationFrequency frequency;
    private LocalTime doNotDisturbStart;
    private LocalTime doNotDisturbEnd;
    private LocalDateTime lastUpdated;

    /**
     * Default constructor
     */
    public NotificationPreference() {
        this.notificationTypes = new HashMap<>();
        this.frequency = NotificationFrequency.IMMEDIATE;
    }

    /**
     * Constructor with userId for creating default preferences
     * 
     * @param userId The ID of the user these preferences belong to
     */
    public NotificationPreference(Long userId) {
        this();
        this.userId = userId;
        this.emailEnabled = true;
        this.smsEnabled = false;
        this.inAppEnabled = true;
        this.frequency = NotificationFrequency.IMMEDIATE;
        // Default do-not-disturb period from 10PM to 7AM
        this.doNotDisturbStart = LocalTime.of(22, 0);
        this.doNotDisturbEnd = LocalTime.of(7, 0);
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Checks if a specific channel is enabled for a notification type
     *
     * @param notificationType The type of notification to check
     * @param channel The channel to check (EMAIL, SMS, IN_APP)
     * @return true if the channel is enabled for the specified notification type
     */
    public boolean isChannelEnabledForType(String notificationType, String channel) {
        if (notificationType == null || channel == null) {
            return false;
        }

        // Check if the general channel setting is enabled
        if (!isChannelEnabled(channel)) {
            return false;
        }

        // Check if the specific notification type exists and has the channel enabled
        Set<String> enabledChannels = notificationTypes.get(notificationType);
        return enabledChannels != null && enabledChannels.contains(channel);
    }

    /**
     * Checks if a given time falls within the do-not-disturb period
     *
     * @param time The time to check
     * @return true if the time is within the do-not-disturb period
     */
    public boolean isDuringDoNotDisturb(LocalTime time) {
        if (time == null || doNotDisturbStart == null || doNotDisturbEnd == null) {
            return false;
        }

        // Handle case where do-not-disturb period spans midnight
        if (doNotDisturbStart.isAfter(doNotDisturbEnd)) {
            return !time.isBefore(doNotDisturbStart) || !time.isAfter(doNotDisturbEnd);
        } else {
            return !time.isBefore(doNotDisturbStart) && !time.isAfter(doNotDisturbEnd);
        }
    }

    /**
     * Enables a notification channel for all notification types
     *
     * @param channel The channel to enable (EMAIL, SMS, IN_APP)
     */
    public void enableChannel(String channel) {
        if (channel == null) {
            return;
        }

        switch (channel.toUpperCase()) {
            case "EMAIL":
                this.emailEnabled = true;
                break;
            case "SMS":
                this.smsEnabled = true;
                break;
            case "IN_APP":
                this.inAppEnabled = true;
                break;
            default:
                // Unknown channel type
                return;
        }

        // Enable this channel for all notification types
        for (Map.Entry<String, Set<String>> entry : notificationTypes.entrySet()) {
            entry.getValue().add(channel.toUpperCase());
        }

        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Disables a notification channel for all notification types
     *
     * @param channel The channel to disable (EMAIL, SMS, IN_APP)
     */
    public void disableChannel(String channel) {
        if (channel == null) {
            return;
        }

        switch (channel.toUpperCase()) {
            case "EMAIL":
                this.emailEnabled = false;
                break;
            case "SMS":
                this.smsEnabled = false;
                break;
            case "IN_APP":
                this.inAppEnabled = false;
                break;
            default:
                // Unknown channel type
                return;
        }

        // Disable this channel for all notification types
        for (Map.Entry<String, Set<String>> entry : notificationTypes.entrySet()) {
            entry.getValue().remove(channel.toUpperCase());
        }

        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Helper method to check if a channel is generally enabled
     *
     * @param channel The channel to check
     * @return true if the channel is enabled
     */
    private boolean isChannelEnabled(String channel) {
        if (channel == null) {
            return false;
        }

        switch (channel.toUpperCase()) {
            case "EMAIL":
                return emailEnabled;
            case "SMS":
                return smsEnabled;
            case "IN_APP":
                return inAppEnabled;
            default:
                return false;
        }
    }

    /**
     * Add a notification type with default enabled channels
     * 
     * @param notificationType The notification type to add
     */
    public void addNotificationType(String notificationType) {
        if (notificationType == null) {
            return;
        }
        
        Set<String> enabledChannels = new HashSet<>();
        if (emailEnabled) {
            enabledChannels.add("EMAIL");
        }
        if (smsEnabled) {
            enabledChannels.add("SMS");
        }
        if (inAppEnabled) {
            enabledChannels.add("IN_APP");
        }
        
        notificationTypes.put(notificationType, enabledChannels);
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Enable a specific channel for a notification type
     * 
     * @param notificationType The notification type
     * @param channel The channel to enable
     */
    public void enableChannelForType(String notificationType, String channel) {
        if (notificationType == null || channel == null) {
            return;
        }
        
        // Ensure the notification type exists
        if (!notificationTypes.containsKey(notificationType)) {
            addNotificationType(notificationType);
        }
        
        notificationTypes.get(notificationType).add(channel.toUpperCase());
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Disable a specific channel for a notification type
     * 
     * @param notificationType The notification type
     * @param channel The channel to disable
     */
    public void disableChannelForType(String notificationType, String channel) {
        if (notificationType == null || channel == null || !notificationTypes.containsKey(notificationType)) {
            return;
        }
        
        notificationTypes.get(notificationType).remove(channel.toUpperCase());
        this.lastUpdated = LocalDateTime.now();
    }
    
    /**
     * Gets all enabled channels across all notification types
     *
     * @return A set of all enabled channels
     */
    public Set<String> getEnabledChannels() {
        Set<String> enabledChannels = new HashSet<>();
        if (emailEnabled) {
            enabledChannels.add("EMAIL");
        }
        if (smsEnabled) {
            enabledChannels.add("SMS");
        }
        if (inAppEnabled) {
            enabledChannels.add("IN_APP");
        }
        
        // Add any additional channels that might be in the notification types
        for (Map.Entry<String, Set<String>> entry : notificationTypes.entrySet()) {
            enabledChannels.addAll(entry.getValue());
        }
        
        return enabledChannels;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public boolean isEmailEnabled() {
        return emailEnabled;
    }

    public void setEmailEnabled(boolean emailEnabled) {
        this.emailEnabled = emailEnabled;
        this.lastUpdated = LocalDateTime.now();
    }

    public boolean isSmsEnabled() {
        return smsEnabled;
    }

    public void setSmsEnabled(boolean smsEnabled) {
        this.smsEnabled = smsEnabled;
        this.lastUpdated = LocalDateTime.now();
    }

    public boolean isInAppEnabled() {
        return inAppEnabled;
    }

    public void setInAppEnabled(boolean inAppEnabled) {
        this.inAppEnabled = inAppEnabled;
        this.lastUpdated = LocalDateTime.now();
    }

    public Map<String, Set<String>> getNotificationTypes() {
        return notificationTypes;
    }

    public void setNotificationTypes(Map<String, Set<String>> notificationTypes) {
        this.notificationTypes = notificationTypes;
        this.lastUpdated = LocalDateTime.now();
    }

    public NotificationFrequency getFrequency() {
        return frequency;
    }

    public void setFrequency(NotificationFrequency frequency) {
        this.frequency = frequency;
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalTime getDoNotDisturbStart() {
        return doNotDisturbStart;
    }

    public void setDoNotDisturbStart(LocalTime doNotDisturbStart) {
        this.doNotDisturbStart = doNotDisturbStart;
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalTime getDoNotDisturbEnd() {
        return doNotDisturbEnd;
    }

    public void setDoNotDisturbEnd(LocalTime doNotDisturbEnd) {
        this.doNotDisturbEnd = doNotDisturbEnd;
        this.lastUpdated = LocalDateTime.now();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return "NotificationPreference{" +
                "id=" + id +
                ", userId=" + userId +
                ", emailEnabled=" + emailEnabled +
                ", smsEnabled=" + smsEnabled +
                ", inAppEnabled=" + inAppEnabled +
                ", notificationTypes=" + notificationTypes +
                ", frequency=" + frequency +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}