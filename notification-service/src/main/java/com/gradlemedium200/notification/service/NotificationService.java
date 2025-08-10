package com.gradlemedium200.notification.service;

import com.gradlemedium200.notification.controller.NotificationController.NotificationRequest;
import com.gradlemedium200.notification.model.NotificationMessage;

import java.util.List;
import java.util.Map;

/**
 * Service interface for sending and managing notifications.
 * Provides methods for sending notifications to users via different channels,
 * tracking notification status, and managing user preferences.
 */
public interface NotificationService {
    
    /**
     * Sends a notification to a user using a specified template.
     *
     * @param recipientId The ID of the recipient user
     * @param templateName The name of the template to use for notification content
     * @param variables Map of variables to be used in the template
     * @return true if notification was successfully queued, false otherwise
     */
    boolean sendNotification(Long recipientId, String templateName, Map<String, Object> variables);
    
    /**
     * Sends a notification using request object containing recipient and template details
     * 
     * @param request The notification request object
     * @return true if notification was successfully queued, false otherwise
     */
    boolean sendNotification(NotificationRequest request);
    
    /**
     * Sends a notification to all active users using a specified template.
     *
     * @param templateName The name of the template to use for notification content
     * @param variables Map of variables to be used in the template
     * @return The number of users to whom the notification was successfully sent
     */
    int sendNotificationToAll(String templateName, Map<String, Object> variables);
    
    /**
     * Sends a pre-constructed notification message.
     *
     * @param notification The notification message to send
     * @return true if notification was successfully queued, false otherwise
     */
    boolean sendDirectNotification(NotificationMessage notification);
    
    /**
     * Gets all notifications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of notifications for the user
     */
    List<NotificationMessage> getNotificationsForUser(Long userId);
    
    /**
     * Marks a notification as read.
     *
     * @param notificationId The ID of the notification to mark
     * @return true if notification was successfully marked as read, false otherwise
     */
    boolean markAsRead(Long notificationId);
    
    /**
     * Marks a notification as read (alias for markAsRead).
     *
     * @param notificationId The ID of the notification to mark
     * @return true if notification was successfully marked as read, false otherwise
     */
    boolean markNotificationAsRead(Long notificationId);
    
    /**
     * Gets the count of unread notifications for a user.
     *
     * @param userId The ID of the user
     * @return The number of unread notifications
     */
    int getUnreadCount(Long userId);
    
    /**
     * Gets the count of unread notifications for a user (alias for getUnreadCount).
     *
     * @param userId The ID of the user
     * @return The number of unread notifications
     */
    int getUnreadNotificationCount(Long userId);
}