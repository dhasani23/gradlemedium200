package com.gradlemedium200.notification.channel;

import com.gradlemedium200.notification.model.NotificationMessage;

/**
 * Interface for different notification channels that can deliver messages.
 * This interface defines the contract that all notification channel implementations 
 * must follow to ensure consistent handling of notifications across various
 * delivery mechanisms (email, SMS, in-app, etc.).
 */
public interface NotificationChannel {

    /**
     * Sends a notification through this channel.
     * 
     * @param message The notification message to send
     * @return true if the notification was sent successfully, false otherwise
     */
    boolean send(NotificationMessage message);
    
    /**
     * Returns the type identifier for this channel (e.g., "EMAIL", "SMS", "IN_APP").
     * This identifier is used to match notifications with appropriate channels.
     * 
     * @return String representing the channel type
     */
    String getChannelType();
    
    /**
     * Checks if this channel can handle the given message. This could involve
     * checking the message's channelType field or other properties to determine
     * compatibility with this channel.
     * 
     * @param message The notification message to check
     * @return true if this channel supports sending this message, false otherwise
     */
    boolean supportsMessage(NotificationMessage message);
    
    /**
     * Formats the notification message for this specific channel. Different channels
     * may have different formatting requirements (e.g., HTML for email, plain text
     * with character limits for SMS).
     * 
     * @param message The notification message to format
     * @return String representation of the formatted message
     * 
     * @throws UnsupportedOperationException if the message cannot be formatted for this channel
     * @throws IllegalArgumentException if the message is missing required fields
     * 
     * TODO: Consider adding support for rich content formatting (images, links)
     * FIXME: Current implementation may not handle all special characters properly
     */
    String formatMessage(NotificationMessage message);
}