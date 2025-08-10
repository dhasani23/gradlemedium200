package com.gradlemedium200.notification.service;

import com.gradlemedium200.notification.channel.NotificationChannel;
import com.gradlemedium200.notification.controller.NotificationController.NotificationRequest;
import com.gradlemedium200.notification.model.NotificationMessage;
import com.gradlemedium200.notification.model.NotificationPreference;
import com.gradlemedium200.notification.model.NotificationPriority;
import com.gradlemedium200.notification.model.NotificationStatus;
import com.gradlemedium200.notification.queue.NotificationQueue;
import com.gradlemedium200.notification.repository.NotificationRepository;
import com.gradlemedium200.notification.template.TemplateEngine;
import com.gradlemedium200.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Main service implementation that orchestrates notification creation, formatting, and delivery across channels.
 * This service handles the core notification functionality, including:
 * - Template-based notification creation
 * - Channel selection based on user preferences
 * - Notification queuing and delivery
 * - Notification status management
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final List<NotificationChannel> notificationChannels;
    private final TemplateEngine templateEngine;
    private final NotificationQueue notificationQueue;
    private final NotificationRepository notificationRepository;
    private final UserService userService;
    private final NotificationPreferenceService notificationPreferenceService;

    /**
     * Constructor for dependency injection.
     *
     * @param notificationChannels List of available notification channels
     * @param templateEngine Template processor for notification content
     * @param notificationQueue Queue for processing notifications
     * @param notificationRepository Repository for notification persistence
     * @param userService Service for user-related operations
     * @param notificationPreferenceService Service for user notification preferences
     */
    @Autowired
    public NotificationServiceImpl(
            List<NotificationChannel> notificationChannels,
            TemplateEngine templateEngine,
            NotificationQueue notificationQueue,
            NotificationRepository notificationRepository,
            UserService userService,
            NotificationPreferenceService notificationPreferenceService) {
        this.notificationChannels = notificationChannels;
        this.templateEngine = templateEngine;
        this.notificationQueue = notificationQueue;
        this.notificationRepository = notificationRepository;
        this.userService = userService;
        this.notificationPreferenceService = notificationPreferenceService;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean sendNotification(NotificationRequest request) {
        if (request == null) {
            logger.error("Cannot send notification: request is null");
            return false;
        }
        
        try {
            Map<String, Object> variables = request.getTemplateParams();
            if (variables == null) {
                variables = new HashMap<>();
            }
            
            // Add priority to variables if specified
            if (request.getPriority() != null && !request.getPriority().trim().isEmpty()) {
                variables.put("priority", request.getPriority());
            }
            
            return sendNotification(request.getRecipientId(), request.getTemplateCode(), variables);
        } catch (Exception e) {
            logger.error("Error sending notification from request: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean sendNotification(Long recipientId, String templateName, Map<String, Object> variables) {
        logger.debug("Sending notification to user {} using template: {}", recipientId, templateName);
        
        if (recipientId == null) {
            logger.error("Cannot send notification: recipient ID is null");
            return false;
        }
        
        if (templateName == null || templateName.trim().isEmpty()) {
            logger.error("Cannot send notification: template name is null or empty");
            return false;
        }
        
        // Validate if user exists
        if (!userService.findById(recipientId).isPresent()) {
            logger.warn("User {} not found, notification will not be sent", recipientId);
            return false;
        }
        
        try {
            // Get user's preferred channels
            List<NotificationChannel> userChannels = getChannelsForUser(recipientId);
            
            if (userChannels.isEmpty()) {
                logger.warn("No enabled notification channels found for user {}", recipientId);
                return false;
            }
            
            // Create and send notification for each enabled channel
            boolean atLeastOneSuccess = false;
            
            for (NotificationChannel channel : userChannels) {
                try {
                    // Create notification using the appropriate channel type
                    NotificationMessage notification = createNotificationFromTemplate(
                            recipientId, 
                            templateName, 
                            variables, 
                            channel.getChannelType());
                    
                    // Attempt to send via this channel
                    boolean success = sendDirectNotification(notification);
                    
                    if (success) {
                        atLeastOneSuccess = true;
                    }
                } catch (Exception e) {
                    logger.error("Failed to send notification to user {} via channel {}: {}", 
                            recipientId, channel.getChannelType(), e.getMessage());
                }
            }
            
            return atLeastOneSuccess;
        } catch (Exception e) {
            logger.error("Error sending notification to user {}: {}", recipientId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int sendNotificationToAll(String templateName, Map<String, Object> variables) {
        logger.info("Sending notification to all users using template: {}", templateName);
        
        if (templateName == null || templateName.trim().isEmpty()) {
            logger.error("Cannot send notification: template name is null or empty");
            return 0;
        }
        
        try {
            // Get all active users
            List<Long> userIds = userService.findAllActiveUserIds();
            int successCount = 0;
            
            if (userIds.isEmpty()) {
                logger.warn("No active users found, no notifications will be sent");
                return 0;
            }
            
            logger.info("Attempting to send notifications to {} users", userIds.size());
            
            // Send notifications to each user
            for (Long userId : userIds) {
                try {
                    boolean success = sendNotification(userId, templateName, variables);
                    if (success) {
                        successCount++;
                    }
                } catch (Exception e) {
                    logger.error("Error sending notification to user {}: {}", userId, e.getMessage());
                }
            }
            
            logger.info("Successfully sent notifications to {}/{} users", successCount, userIds.size());
            return successCount;
        } catch (Exception e) {
            logger.error("Error sending notifications to all users: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean sendDirectNotification(NotificationMessage notification) {
        if (notification == null) {
            logger.error("Cannot send notification: notification is null");
            return false;
        }
        
        try {
            // Save the notification first
            notification.setStatus(NotificationStatus.PENDING);
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
            
            // Queue the notification for processing
            boolean queued = notificationQueue.enqueue(notification);
            
            if (!queued) {
                logger.error("Failed to queue notification: {}", notification.getId());
                notification.setStatus(NotificationStatus.FAILED);
                notificationRepository.save(notification);
                return false;
            }
            
            logger.debug("Notification queued successfully: {}", notification.getId());
            return true;
        } catch (Exception e) {
            logger.error("Error sending direct notification: {}", e.getMessage(), e);
            
            // Update status in case of exception
            try {
                notification.setStatus(NotificationStatus.FAILED);
                notificationRepository.save(notification);
            } catch (Exception saveEx) {
                logger.error("Could not update notification status after failure: {}", saveEx.getMessage());
            }
            
            return false;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<NotificationMessage> getNotificationsForUser(Long userId) {
        if (userId == null) {
            logger.error("Cannot get notifications: user ID is null");
            return Collections.emptyList();
        }
        
        try {
            // Convert Long userId to String for NotificationMessage compatibility
            String recipientId = userId.toString();
            return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        } catch (Exception e) {
            logger.error("Error retrieving notifications for user {}: {}", userId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public boolean markAsRead(Long notificationId) {
        if (notificationId == null) {
            logger.error("Cannot mark notification as read: notification ID is null");
            return false;
        }
        
        try {
            // Convert Long notificationId to String for repository's findById method
            Optional<NotificationMessage> optionalNotification = notificationRepository.findById(notificationId.toString());
            
            if (!optionalNotification.isPresent()) {
                logger.warn("Notification {} not found", notificationId);
                return false;
            }
            
            NotificationMessage notification = optionalNotification.get();
            
            // Add read flag to metadata
            notification.addMetadata("read", true);
            notification.addMetadata("readAt", LocalDateTime.now());
            notification.setUpdatedAt(LocalDateTime.now());
            
            // Save the updated notification
            notificationRepository.save(notification);
            
            logger.debug("Notification {} marked as read", notificationId);
            return true;
        } catch (Exception e) {
            logger.error("Error marking notification {} as read: {}", notificationId, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean markNotificationAsRead(Long notificationId) {
        return markAsRead(notificationId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public int getUnreadCount(Long userId) {
        if (userId == null) {
            logger.error("Cannot get unread count: user ID is null");
            return 0;
        }
        
        try {
            // Convert Long userId to String for NotificationMessage compatibility
            String recipientId = userId.toString();
            
            // Get all notifications for the user
            List<NotificationMessage> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
            
            // Count notifications without "read" flag in metadata or where it's false
            int unreadCount = 0;
            for (NotificationMessage notification : notifications) {
                Map<String, Object> metadata = notification.getMetadata();
                if (metadata == null || !metadata.containsKey("read") || !(Boolean) metadata.get("read")) {
                    unreadCount++;
                }
            }
            
            return unreadCount;
        } catch (Exception e) {
            logger.error("Error getting unread count for user {}: {}", userId, e.getMessage(), e);
            return 0;
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public int getUnreadNotificationCount(Long userId) {
        return getUnreadCount(userId);
    }

    /**
     * Gets the enabled notification channels for a user based on their preferences.
     * 
     * @param userId The ID of the user
     * @return List of enabled notification channels for the user
     */
    public List<NotificationChannel> getChannelsForUser(Long userId) {
        logger.debug("Getting enabled notification channels for user: {}", userId);
        
        if (userId == null) {
            logger.error("Cannot get channels: user ID is null");
            return Collections.emptyList();
        }
        
        try {
            // Get user preferences
            final NotificationPreference preferences = notificationPreferenceService.getPreferences(userId);
            
            if (preferences == null) {
                // Use default preferences (create them if necessary)
                final NotificationPreference defaultPreferences = notificationPreferenceService.createDefaultPreferences(userId);
                return filterChannelsByPreference(defaultPreferences);
            }
            
            return filterChannelsByPreference(preferences);
        } catch (Exception e) {
            logger.error("Error getting enabled channels for user {}: {}", userId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Filter channels based on user preferences
     * 
     * @param preferences The user's notification preferences
     * @return List of enabled notification channels based on preferences
     */
    private List<NotificationChannel> filterChannelsByPreference(final NotificationPreference preferences) {
        return notificationChannels.stream()
                .filter(createChannelFilter(preferences))
                .collect(Collectors.toList());
    }
    
    /**
     * Create a predicate to filter channels based on user preferences
     * 
     * @param preferences The user's notification preferences
     * @return A predicate that checks if a channel is enabled
     */
    private Predicate<NotificationChannel> createChannelFilter(final NotificationPreference preferences) {
        return channel -> {
            String channelType = channel.getChannelType();
            
            switch (channelType) {
                case "EMAIL":
                    return preferences.isEmailEnabled();
                case "SMS":
                    return preferences.isSmsEnabled();
                case "IN_APP":
                    return preferences.isInAppEnabled();
                default:
                    // For unknown channel types, check enabled channels collection
                    return preferences.getEnabledChannels().contains(channelType);
            }
        };
    }

    /**
     * Creates a notification message from a template for a specific channel.
     * 
     * @param recipientId The ID of the recipient
     * @param templateName The name of the template to use
     * @param variables Map of variables to be used in the template
     * @param channelType The type of channel for which to create the notification
     * @return The created notification message
     * @throws IllegalArgumentException If the template does not exist or is invalid
     */
    public NotificationMessage createNotificationFromTemplate(
            Long recipientId, 
            String templateName, 
            Map<String, Object> variables, 
            String channelType) {
        
        logger.debug("Creating notification from template: {} for channel: {}", templateName, channelType);
        
        if (recipientId == null) {
            throw new IllegalArgumentException("Recipient ID cannot be null");
        }
        
        if (templateName == null || templateName.trim().isEmpty()) {
            throw new IllegalArgumentException("Template name cannot be null or empty");
        }
        
        if (channelType == null || channelType.trim().isEmpty()) {
            throw new IllegalArgumentException("Channel type cannot be null or empty");
        }
        
        // Make a copy of the variables to ensure type safety
        Map<String, Object> safeVariables = (variables != null) 
                                           ? new HashMap<>(variables) 
                                           : new HashMap<>();
        
        // Validate the template variables
        if (!templateEngine.validateTemplateVariables(templateName, safeVariables)) {
            throw new IllegalArgumentException("Invalid template variables for template: " + templateName);
        }
        
        // Process the template content for this channel
        String content = templateEngine.processTemplate(templateName, safeVariables, channelType);
        
        // Get the template to extract subject information
        Object template = templateEngine.getTemplate(templateName);
        
        // Create a new notification message
        NotificationMessage notification = new NotificationMessage();
        notification.setRecipientId(recipientId.toString());
        notification.setContent(content);
        notification.setChannelType(channelType);  // Set channelType instead of type
        notification.setType(templateName);        // Use templateName as type
        
        // Set priority if specified in variables
        if (safeVariables.containsKey("priority")) {
            String priorityStr = safeVariables.get("priority").toString();
            try {
                NotificationPriority priority = NotificationPriority.valueOf(priorityStr.toUpperCase());
                notification.setPriority(priority);
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid priority: {}. Using default.", priorityStr);
            }
        }
        
        // Set subject
        notification.setSubject("Notification: " + templateName.replaceAll("[-_]", " "));
        
        // Add metadata
        notification.addMetadata("templateName", templateName);
        notification.addMetadata("channelType", channelType);
        
        return notification;
    }
}