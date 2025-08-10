package com.gradlemedium200.webapi.model.request;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Request model for updating notification preferences.
 * Contains user's preferences for receiving notifications across different channels.
 */
public class NotificationPreferencesRequest {

    private Boolean emailEnabled;
    
    private Boolean smsEnabled;
    
    private Boolean inAppEnabled;
    
    private Map<String, Set<String>> notificationTypes = new HashMap<>();
    
    private String frequency;
    
    private LocalTime doNotDisturbStart;
    
    private LocalTime doNotDisturbEnd;

    /**
     * Default constructor
     */
    public NotificationPreferencesRequest() {
    }

    /**
     * Constructor with all fields
     *
     * @param emailEnabled Whether email notifications are enabled
     * @param smsEnabled Whether SMS notifications are enabled
     * @param inAppEnabled Whether in-app notifications are enabled
     * @param notificationTypes Map of notification types to channels
     * @param frequency Notification frequency preference
     * @param doNotDisturbStart Start of do-not-disturb period
     * @param doNotDisturbEnd End of do-not-disturb period
     */
    public NotificationPreferencesRequest(Boolean emailEnabled, Boolean smsEnabled, Boolean inAppEnabled,
                                         Map<String, Set<String>> notificationTypes, String frequency,
                                         LocalTime doNotDisturbStart, LocalTime doNotDisturbEnd) {
        this.emailEnabled = emailEnabled;
        this.smsEnabled = smsEnabled;
        this.inAppEnabled = inAppEnabled;
        this.notificationTypes = notificationTypes;
        this.frequency = frequency;
        this.doNotDisturbStart = doNotDisturbStart;
        this.doNotDisturbEnd = doNotDisturbEnd;
    }

    /**
     * Get whether email notifications are enabled
     *
     * @return Whether email notifications are enabled
     */
    public Boolean getEmailEnabled() {
        return emailEnabled;
    }

    /**
     * Set whether email notifications are enabled
     *
     * @param emailEnabled Whether email notifications are enabled
     */
    public void setEmailEnabled(Boolean emailEnabled) {
        this.emailEnabled = emailEnabled;
    }

    /**
     * Get whether SMS notifications are enabled
     *
     * @return Whether SMS notifications are enabled
     */
    public Boolean getSmsEnabled() {
        return smsEnabled;
    }

    /**
     * Set whether SMS notifications are enabled
     *
     * @param smsEnabled Whether SMS notifications are enabled
     */
    public void setSmsEnabled(Boolean smsEnabled) {
        this.smsEnabled = smsEnabled;
    }

    /**
     * Get whether in-app notifications are enabled
     *
     * @return Whether in-app notifications are enabled
     */
    public Boolean getInAppEnabled() {
        return inAppEnabled;
    }

    /**
     * Set whether in-app notifications are enabled
     *
     * @param inAppEnabled Whether in-app notifications are enabled
     */
    public void setInAppEnabled(Boolean inAppEnabled) {
        this.inAppEnabled = inAppEnabled;
    }

    /**
     * Get the notification types map
     *
     * @return The notification types map
     */
    public Map<String, Set<String>> getNotificationTypes() {
        return notificationTypes;
    }

    /**
     * Set the notification types map
     *
     * @param notificationTypes The notification types map
     */
    public void setNotificationTypes(Map<String, Set<String>> notificationTypes) {
        this.notificationTypes = notificationTypes;
    }

    /**
     * Get the notification frequency preference
     *
     * @return The notification frequency preference
     */
    public String getFrequency() {
        return frequency;
    }

    /**
     * Set the notification frequency preference
     *
     * @param frequency The notification frequency preference
     */
    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    /**
     * Get the start of do-not-disturb period
     *
     * @return The start of do-not-disturb period
     */
    public LocalTime getDoNotDisturbStart() {
        return doNotDisturbStart;
    }

    /**
     * Set the start of do-not-disturb period
     *
     * @param doNotDisturbStart The start of do-not-disturb period
     */
    public void setDoNotDisturbStart(LocalTime doNotDisturbStart) {
        this.doNotDisturbStart = doNotDisturbStart;
    }

    /**
     * Get the end of do-not-disturb period
     *
     * @return The end of do-not-disturb period
     */
    public LocalTime getDoNotDisturbEnd() {
        return doNotDisturbEnd;
    }

    /**
     * Set the end of do-not-disturb period
     *
     * @param doNotDisturbEnd The end of do-not-disturb period
     */
    public void setDoNotDisturbEnd(LocalTime doNotDisturbEnd) {
        this.doNotDisturbEnd = doNotDisturbEnd;
    }

    @Override
    public String toString() {
        return "NotificationPreferencesRequest{" +
                "emailEnabled=" + emailEnabled +
                ", smsEnabled=" + smsEnabled +
                ", inAppEnabled=" + inAppEnabled +
                ", notificationTypes=" + notificationTypes +
                ", frequency='" + frequency + '\'' +
                ", doNotDisturbStart=" + doNotDisturbStart +
                ", doNotDisturbEnd=" + doNotDisturbEnd +
                '}';
    }
}