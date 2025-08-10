package com.gradlemedium200.notification.channel.impl;

import com.gradlemedium200.notification.channel.NotificationChannel;
import com.gradlemedium200.notification.model.NotificationMessage;
import com.gradlemedium200.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * In-app notification channel implementation that sends notifications to user's app inbox.
 * This channel stores notifications in the database which can be later retrieved through 
 * the user's application interface.
 */
@Service
public class InAppNotificationChannel implements NotificationChannel {
    
    private static final Logger logger = LoggerFactory.getLogger(InAppNotificationChannel.class);
    private static final String CHANNEL_TYPE = "IN_APP";
    
    private final NotificationRepository notificationRepository;
    
    /**
     * Constructor with repository dependency injection
     *
     * @param notificationRepository Repository for persisting in-app notifications
     */
    @Autowired
    public InAppNotificationChannel(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    
    /**
     * Saves the notification as an in-app message.
     * This method stores the notification in the database with appropriate status
     * so that it can be displayed in the user's application inbox.
     *
     * @param message The notification message to send
     * @return true if the notification was successfully saved, false otherwise
     */
    @Override
    @Transactional
    public boolean send(NotificationMessage message) {
        try {
            if (!supportsMessage(message)) {
                logger.warn("Message not supported for IN_APP channel: {}", message.getId());
                return false;
            }
            
            // Set appropriate status and timestamps for in-app notification
            message.setChannelType(CHANNEL_TYPE);
            message.markAsSent(); // This will update the status and set sentAt timestamp
            
            // Store the notification in the repository
            notificationRepository.save(message);
            
            logger.info("In-app notification saved successfully for user {}: {}", 
                    message.getRecipientId(), message.getSubject());
            return true;
        } catch (Exception e) {
            logger.error("Failed to save in-app notification for user {}: {}", 
                    message.getRecipientId(), e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Returns the channel type identifier.
     *
     * @return IN_APP as the channel type string
     */
    @Override
    public String getChannelType() {
        return CHANNEL_TYPE;
    }
    
    /**
     * Checks if the message is intended for in-app channel.
     * A message is supported if its channel type is either null (not yet assigned)
     * or explicitly set to IN_APP.
     *
     * @param message The notification message to check
     * @return true if the message can be sent through this channel
     */
    @Override
    public boolean supportsMessage(NotificationMessage message) {
        if (message == null) {
            return false;
        }
        
        // Message is supported if channel type is not specified (will be assigned)
        // or if it's explicitly set to this channel's type
        return message.getChannelType() == null || 
               CHANNEL_TYPE.equals(message.getChannelType());
    }
    
    /**
     * Formats the notification message for in-app display.
     * For in-app notifications, this typically involves preparing a concise 
     * version of the content suitable for display in a notification center.
     *
     * @param message The notification message to format
     * @return The formatted message content for in-app display
     */
    @Override
    public String formatMessage(NotificationMessage message) {
        if (message == null) {
            return "";
        }
        
        // For in-app notifications, we might want to truncate or format the content
        // differently based on the UI requirements
        String content = message.getContent();
        
        // Simple formatting - truncate if too long and add ellipsis
        final int MAX_LENGTH = 200;
        if (content != null && content.length() > MAX_LENGTH) {
            content = content.substring(0, MAX_LENGTH) + "...";
        }
        
        return content;
    }
    
    /**
     * Marks an in-app notification as read by the user.
     * This changes the status of the notification in the database.
     *
     * @param notificationId ID of the notification to mark as read
     * @return true if the notification was successfully marked as read, false otherwise
     */
    @Transactional
    public boolean markAsRead(Long notificationId) {
        try {
            // Convert Long notificationId to String for repository's findById method
            String notificationIdStr = notificationId.toString();
            Optional<NotificationMessage> messageOpt = notificationRepository.findById(notificationIdStr);
            
            if (!messageOpt.isPresent()) {
                logger.warn("Cannot mark notification as read: notification with ID {} not found", notificationId);
                return false;
            }
            
            NotificationMessage message = messageOpt.get();
            
            // Only mark as read if it's an in-app notification
            if (!CHANNEL_TYPE.equals(message.getChannelType())) {
                logger.warn("Cannot mark notification as read: notification {} is not an in-app notification", notificationId);
                return false;
            }
            
            // Update the status to reflect that it's been read
            message.markAsDelivered(); // Assuming "delivered" status is used for "read" notifications
            message.addMetadata("readAt", LocalDateTime.now().toString());
            
            notificationRepository.save(message);
            logger.info("Notification {} marked as read", notificationId);
            
            return true;
        } catch (Exception e) {
            logger.error("Error marking notification {} as read: {}", notificationId, e.getMessage(), e);
            return false;
        }
    }
    
    // TODO: Add method to retrieve unread notifications count for a user
    // TODO: Add method to retrieve all in-app notifications for a user with pagination
}