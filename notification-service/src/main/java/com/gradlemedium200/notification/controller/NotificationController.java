package com.gradlemedium200.notification.controller;

import com.gradlemedium200.notification.model.NotificationMessage;
import com.gradlemedium200.notification.model.NotificationPreference;
import com.gradlemedium200.notification.service.NotificationPreferenceService;
import com.gradlemedium200.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for notification operations like sending notifications and managing preferences.
 * This controller handles all API endpoints related to user notifications and their preferences.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationService notificationService;
    private final NotificationPreferenceService preferenceService;

    @Autowired
    public NotificationController(NotificationService notificationService, 
                                  NotificationPreferenceService preferenceService) {
        this.notificationService = notificationService;
        this.preferenceService = preferenceService;
    }

    /**
     * Gets all notifications for a specific user.
     *
     * @param userId The ID of the user to get notifications for
     * @return A list of notification messages for the user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationMessage>> getUserNotifications(@PathVariable Long userId) {
        logger.info("Fetching notifications for user ID: {}", userId);
        
        try {
            List<NotificationMessage> notifications = notificationService.getNotificationsForUser(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            logger.error("Error retrieving notifications for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Sends a notification using a template.
     *
     * @param request The notification request containing recipient and template details
     * @return A response indicating the success or failure of the operation
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendNotification(@RequestBody NotificationRequest request) {
        logger.info("Received request to send notification: {}", request);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = notificationService.sendNotification(request);
            
            if (success) {
                response.put("success", true);
                response.put("message", "Notification sent successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to send notification");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            logger.error("Error sending notification: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error processing notification: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Marks a notification as read.
     *
     * @param notificationId The ID of the notification to mark as read
     * @return A response indicating the success or failure of the operation
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable String notificationId) {
        logger.info("Marking notification as read: {}", notificationId);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Convert String notificationId to Long for service
            Long notificationIdLong;
            try {
                notificationIdLong = Long.parseLong(notificationId);
            } catch (NumberFormatException e) {
                logger.error("Invalid notification ID format: {}", notificationId);
                response.put("success", false);
                response.put("message", "Invalid notification ID format");
                return ResponseEntity.badRequest().body(response);
            }
            
            boolean updated = notificationService.markNotificationAsRead(notificationIdLong);
            
            if (updated) {
                response.put("success", true);
                response.put("message", "Notification marked as read");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Notification not found or already read");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            logger.error("Error marking notification as read: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "Error updating notification: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Gets the count of unread notifications for a user.
     *
     * @param userId The ID of the user to get the unread count for
     * @return The count of unread notifications
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<Map<String, Integer>> getUnreadCount(@PathVariable Long userId) {
        logger.info("Getting unread notification count for user: {}", userId);
        
        try {
            int count = notificationService.getUnreadCount(userId);
            Map<String, Integer> response = Collections.singletonMap("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error getting unread count for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets the notification preferences for a user.
     *
     * @param userId The ID of the user to get preferences for
     * @return The notification preferences for the user
     */
    @GetMapping("/preferences/{userId}")
    public ResponseEntity<NotificationPreference> getUserPreferences(@PathVariable Long userId) {
        logger.info("Getting notification preferences for user: {}", userId);
        
        try {
            NotificationPreference preferences = preferenceService.getPreferencesForUser(userId);
            
            if (preferences != null) {
                return ResponseEntity.ok(preferences);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error retrieving preferences for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates the notification preferences for a user.
     *
     * @param userId The ID of the user to update preferences for
     * @param preferences The updated notification preferences
     * @return The updated notification preferences
     */
    @PutMapping("/preferences/{userId}")
    public ResponseEntity<NotificationPreference> updatePreferences(
            @PathVariable Long userId,
            @RequestBody NotificationPreference preferences) {
        logger.info("Updating preferences for user {}: {}", userId, preferences);
        
        try {
            // Ensure we're updating the correct user's preferences
            if (!userId.equals(preferences.getUserId())) {
                logger.warn("User ID mismatch in preferences update request");
                return ResponseEntity.badRequest().build();
            }
            
            NotificationPreference updatedPreferences = preferenceService.updatePreferences(preferences);
            return ResponseEntity.ok(updatedPreferences);
        } catch (Exception e) {
            logger.error("Error updating preferences for user {}: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Enables a notification channel for a user.
     *
     * @param userId The ID of the user to enable the channel for
     * @param channel The notification channel to enable
     * @return The updated notification preferences
     */
    @PutMapping("/preferences/{userId}/channels/{channel}/enable")
    public ResponseEntity<NotificationPreference> enableChannel(
            @PathVariable Long userId,
            @PathVariable String channel) {
        logger.info("Enabling notification channel {} for user {}", channel, userId);
        
        try {
            NotificationPreference updatedPreferences = preferenceService.enableChannel(userId, channel);
            
            if (updatedPreferences != null) {
                return ResponseEntity.ok(updatedPreferences);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error enabling channel {} for user {}: {}", channel, userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Disables a notification channel for a user.
     *
     * @param userId The ID of the user to disable the channel for
     * @param channel The notification channel to disable
     * @return The updated notification preferences
     */
    @PutMapping("/preferences/{userId}/channels/{channel}/disable")
    public ResponseEntity<NotificationPreference> disableChannel(
            @PathVariable Long userId,
            @PathVariable String channel) {
        logger.info("Disabling notification channel {} for user {}", channel, userId);
        
        try {
            NotificationPreference updatedPreferences = preferenceService.disableChannel(userId, channel);
            
            if (updatedPreferences != null) {
                return ResponseEntity.ok(updatedPreferences);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error disabling channel {} for user {}: {}", channel, userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint to batch update multiple notifications
    // TODO: Add functionality to filter notifications by type and date range
    
    /**
     * Inner class representing a notification request.
     * Used as a request body for sending notifications.
     */
    public static class NotificationRequest {
        private Long recipientId;
        private String templateCode;
        private Map<String, Object> templateParams;
        private String priority;
        
        // Getters and setters
        
        public Long getRecipientId() {
            return recipientId;
        }
        
        public void setRecipientId(Long recipientId) {
            this.recipientId = recipientId;
        }
        
        public String getTemplateCode() {
            return templateCode;
        }
        
        public void setTemplateCode(String templateCode) {
            this.templateCode = templateCode;
        }
        
        public Map<String, Object> getTemplateParams() {
            return templateParams;
        }
        
        public void setTemplateParams(Map<String, Object> templateParams) {
            this.templateParams = templateParams;
        }
        
        public String getPriority() {
            return priority;
        }
        
        public void setPriority(String priority) {
            this.priority = priority;
        }
        
        @Override
        public String toString() {
            return "NotificationRequest{" +
                    "recipientId=" + recipientId +
                    ", templateCode='" + templateCode + '\'' +
                    ", priority='" + priority + '\'' +
                    '}';
        }
    }
}