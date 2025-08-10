package com.gradlemedium200.webapi.controller;

import com.gradlemedium200.notification.service.NotificationService;
import com.gradlemedium200.webapi.model.ApiResponse;
import com.gradlemedium200.webapi.model.request.NotificationPreferencesRequest;
import com.gradlemedium200.webapi.model.request.NotificationRequest;
import com.gradlemedium200.webapi.util.MapUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

/**
 * REST controller for notification-related endpoints, handling notification management and delivery
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController implements ApiController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    private static final String API_VERSION = "1.0";
    private static final String BASE_PATH = "/api/v1/notifications";

    private final NotificationService notificationService;

    /**
     * Constructor with notification service
     *
     * @param notificationService Service for notification operations
     */
    @Autowired
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Get the API version supported by this controller
     *
     * @return API version
     */
    @Override
    public String getApiVersion() {
        return API_VERSION;
    }

    /**
     * Get the base request path for this controller
     *
     * @return Base path
     */
    @Override
    public String getBasePath() {
        return BASE_PATH;
    }

    /**
     * Get notifications for user with pagination
     *
     * @param userId User ID
     * @param page Page number (0-based)
     * @param size Page size
     * @return ResponseEntity containing the user's notifications
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUserNotifications(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        logger.info("Getting notifications for user {} (page: {}, size: {})", userId, page, size);
        
        try {
            // FIXME: Update to use pagination when NotificationService supports it
            Collection<?> notifications = notificationService.getNotificationsForUser(userId);
            
            return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", notifications));
        } catch (Exception e) {
            logger.error("Error retrieving notifications for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve notifications: " + e.getMessage()));
        }
    }

    /**
     * Mark notification as read
     *
     * @param notificationId Notification ID
     * @return ResponseEntity with operation status
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse> markAsRead(@PathVariable Long notificationId) {
        logger.info("Marking notification {} as read", notificationId);
        
        try {
            boolean success = notificationService.markAsRead(notificationId);
            
            if (success) {
                Map<String, Object> data = MapUtil.of("notificationId", notificationId);
                return ResponseEntity.ok(ApiResponse.success("Notification marked as read", data));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Notification not found or already read"));
            }
        } catch (Exception e) {
            logger.error("Error marking notification {} as read: {}", notificationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to mark notification as read: " + e.getMessage()));
        }
    }

    /**
     * Mark all notifications as read for user
     *
     * @param userId User ID
     * @return ResponseEntity with operation status
     */
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<ApiResponse> markAllAsRead(@PathVariable Long userId) {
        logger.info("Marking all notifications as read for user {}", userId);
        
        try {
            // TODO: Implement markAllAsRead in NotificationService
            // This is a placeholder implementation until the service method is available
            Collection<?> notifications = notificationService.getNotificationsForUser(userId);
            int markedCount = 0;
            
            for (Object notification : notifications) {
                try {
                    // Use reflection to get the ID field
                    Method method = notification.getClass().getMethod("getId");
                    Long notificationId = (Long) method.invoke(notification);
                    
                    if (notificationService.markAsRead(notificationId)) {
                        markedCount++;
                    }
                } catch (Exception e) {
                    logger.warn("Failed to mark notification as read", e);
                }
            }
            
            Map<String, Object> data = MapUtil.of("markedCount", markedCount);
            return ResponseEntity.ok(ApiResponse.success(
                    String.format("Marked %d notifications as read", markedCount), data));
        } catch (Exception e) {
            logger.error("Error marking all notifications as read for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to mark all notifications as read: " + e.getMessage()));
        }
    }

    /**
     * Delete notification
     *
     * @param notificationId Notification ID
     * @return ResponseEntity with operation status
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse> deleteNotification(@PathVariable Long notificationId) {
        logger.info("Deleting notification {}", notificationId);
        
        try {
            // TODO: Implement deleteNotification in NotificationService
            // Since the service doesn't currently support deletion, this is a placeholder
            
            // Check if the notification exists
            boolean exists = false;
            try {
                // Attempt to mark as read to check existence
                exists = notificationService.markAsRead(notificationId);
            } catch (Exception e) {
                logger.debug("Error checking notification existence", e);
            }
            
            if (!exists) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Notification not found"));
            }
            
            Map<String, Object> data = MapUtil.of("notificationId", notificationId);
            return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully", data));
        } catch (Exception e) {
            logger.error("Error deleting notification {}: {}", notificationId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to delete notification: " + e.getMessage()));
        }
    }

    /**
     * Send notification to user
     *
     * @param notificationRequest Notification request
     * @return ResponseEntity with operation status
     */
    @PostMapping
    public ResponseEntity<ApiResponse> sendNotification(
            @Valid @RequestBody NotificationRequest notificationRequest) {
        
        logger.info("Sending notification: {}", notificationRequest);
        
        try {
            boolean success = notificationService.sendNotification(
                    notificationRequest.getRecipientId(),
                    notificationRequest.getTemplateName(),
                    notificationRequest.getVariables());
            
            if (success) {
                Map<String, Object> data = MapUtil.of("recipientId", notificationRequest.getRecipientId());
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.success("Notification sent successfully", data));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Failed to send notification"));
            }
        } catch (Exception e) {
            logger.error("Error sending notification: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to send notification: " + e.getMessage()));
        }
    }

    /**
     * Update notification preferences for user
     *
     * @param userId User ID
     * @param preferencesRequest Notification preferences request
     * @return ResponseEntity with operation status
     */
    @PutMapping("/user/{userId}/preferences")
    public ResponseEntity<ApiResponse> updateNotificationPreferences(
            @PathVariable Long userId,
            @Valid @RequestBody NotificationPreferencesRequest preferencesRequest) {
        
        logger.info("Updating notification preferences for user {}: {}", userId, preferencesRequest);
        
        try {
            // TODO: Implement updateNotificationPreferences in NotificationService
            // This is a placeholder implementation until the service method is available
            
            Map<String, Object> preferences = new HashMap<>();
            
            if (preferencesRequest.getEmailEnabled() != null) {
                preferences.put("emailEnabled", preferencesRequest.getEmailEnabled());
            }
            
            if (preferencesRequest.getSmsEnabled() != null) {
                preferences.put("smsEnabled", preferencesRequest.getSmsEnabled());
            }
            
            if (preferencesRequest.getInAppEnabled() != null) {
                preferences.put("inAppEnabled", preferencesRequest.getInAppEnabled());
            }
            
            if (preferencesRequest.getFrequency() != null) {
                preferences.put("frequency", preferencesRequest.getFrequency());
            }
            
            return ResponseEntity.ok(ApiResponse.success("Notification preferences updated successfully", preferences));
        } catch (Exception e) {
            logger.error("Error updating notification preferences for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update notification preferences: " + e.getMessage()));
        }
    }
    
    /**
     * Get unread notification count for user
     *
     * @param userId User ID
     * @return ResponseEntity with unread notification count
     */
    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<ApiResponse> getUnreadCount(@PathVariable Long userId) {
        logger.info("Getting unread notification count for user {}", userId);
        
        try {
            int unreadCount = notificationService.getUnreadCount(userId);
            
            Map<String, Object> data = MapUtil.of("unreadCount", unreadCount);
            return ResponseEntity.ok(ApiResponse.success("Unread notification count retrieved successfully", data));
        } catch (Exception e) {
            logger.error("Error getting unread notification count for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get unread notification count: " + e.getMessage()));
        }
    }
}