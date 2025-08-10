package com.gradlemedium200.notification.service;

import com.gradlemedium200.notification.model.NotificationFrequency;
import com.gradlemedium200.notification.model.NotificationPreference;
import com.gradlemedium200.notification.repository.NotificationPreferenceRepository;
import com.gradlemedium200.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Service for managing user notification preferences.
 * This service provides functionality to retrieve, update, and manage
 * notification preferences for users, including channel enablement,
 * do-not-disturb periods, and notification frequency settings.
 */
@Service
public class NotificationPreferenceService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationPreferenceService.class);

    private final NotificationPreferenceRepository notificationPreferenceRepository;
    private final UserService userService;

    /**
     * Constructor for dependency injection.
     *
     * @param notificationPreferenceRepository Repository for notification preferences
     * @param userService Service for user-related operations
     */
    @Autowired
    public NotificationPreferenceService(
            NotificationPreferenceRepository notificationPreferenceRepository,
            UserService userService) {
        this.notificationPreferenceRepository = notificationPreferenceRepository;
        this.userService = userService;
    }

    /**
     * Gets notification preferences for a user.
     * If preferences don't exist, returns null.
     *
     * @param userId The user ID
     * @return NotificationPreference or null if not found
     */
    @Transactional(readOnly = true)
    public NotificationPreference getPreferences(Long userId) {
        if (userId == null) {
            logger.warn("Attempted to get preferences with null userId");
            return null;
        }

        // Verify user exists
        try {
            if (!userService.findById(userId).isPresent()) {
                logger.warn("Attempted to get preferences for non-existent user: {}", userId);
                return null;
            }
        } catch (Exception e) {
            // Handle case where user service may be unavailable
            logger.error("Error verifying user existence: {}", e.getMessage());
            // Continue anyway, as we may still be able to retrieve preferences
        }

        NotificationPreference preferences = notificationPreferenceRepository.findByUserId(userId);
        
        if (preferences == null) {
            logger.info("No preferences found for user {}", userId);
        }
        
        return preferences;
    }
    
    /**
     * Gets notification preferences for a user.
     * Alias for getPreferences.
     *
     * @param userId The user ID
     * @return NotificationPreference or null if not found
     */
    @Transactional(readOnly = true)
    public NotificationPreference getPreferencesForUser(Long userId) {
        return getPreferences(userId);
    }

    /**
     * Saves updated notification preferences for a user.
     * Validates user ID and updates timestamp before saving.
     *
     * @param preferences The notification preferences to save
     * @return The saved notification preferences
     * @throws IllegalArgumentException if preferences or userId is null
     */
    @Transactional
    public NotificationPreference savePreferences(NotificationPreference preferences) {
        if (preferences == null) {
            throw new IllegalArgumentException("Notification preferences cannot be null");
        }
        
        if (preferences.getUserId() == null) {
            throw new IllegalArgumentException("User ID cannot be null in notification preferences");
        }

        // Update last updated timestamp
        preferences.setLastUpdated(LocalDateTime.now());
        
        try {
            return notificationPreferenceRepository.save(preferences);
        } catch (Exception e) {
            logger.error("Error saving preferences for user {}: {}", preferences.getUserId(), e.getMessage());
            throw e;
        }
    }
    
    /**
     * Updates notification preferences for a user.
     *
     * @param preferences The notification preferences to update
     * @return The updated notification preferences
     */
    @Transactional
    public NotificationPreference updatePreferences(NotificationPreference preferences) {
        return savePreferences(preferences);
    }

    /**
     * Enables a specific notification channel for a user.
     *
     * @param userId The user ID
     * @param channel The channel to enable (EMAIL, SMS, IN_APP)
     * @return The updated notification preferences
     * @throws IllegalArgumentException if userId or channel is null
     */
    @Transactional
    public NotificationPreference enableChannel(Long userId, String channel) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null");
        }
        
        NotificationPreference preferences = getOrCreatePreferences(userId);
        
        // Normalize channel name
        String normalizedChannel = channel.toUpperCase();
        
        // Enable the channel
        switch (normalizedChannel) {
            case "EMAIL":
                preferences.setEmailEnabled(true);
                break;
            case "SMS":
                preferences.setSmsEnabled(true);
                break;
            case "IN_APP":
                preferences.setInAppEnabled(true);
                break;
            default:
                logger.warn("Unknown channel type: {}", normalizedChannel);
                throw new IllegalArgumentException("Unknown channel type: " + normalizedChannel);
        }
        
        preferences.enableChannel(normalizedChannel);
        
        return savePreferences(preferences);
    }

    /**
     * Disables a specific notification channel for a user.
     *
     * @param userId The user ID
     * @param channel The channel to disable (EMAIL, SMS, IN_APP)
     * @return The updated notification preferences
     * @throws IllegalArgumentException if userId or channel is null
     */
    @Transactional
    public NotificationPreference disableChannel(Long userId, String channel) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (channel == null) {
            throw new IllegalArgumentException("Channel cannot be null");
        }
        
        NotificationPreference preferences = getOrCreatePreferences(userId);
        
        // Normalize channel name
        String normalizedChannel = channel.toUpperCase();
        
        // Disable the channel
        switch (normalizedChannel) {
            case "EMAIL":
                preferences.setEmailEnabled(false);
                break;
            case "SMS":
                preferences.setSmsEnabled(false);
                break;
            case "IN_APP":
                preferences.setInAppEnabled(false);
                break;
            default:
                logger.warn("Unknown channel type: {}", normalizedChannel);
                throw new IllegalArgumentException("Unknown channel type: " + normalizedChannel);
        }
        
        preferences.disableChannel(normalizedChannel);
        
        return savePreferences(preferences);
    }

    /**
     * Sets the do-not-disturb period for a user.
     * During this period, non-urgent notifications will be queued for later delivery.
     *
     * @param userId The user ID
     * @param startTime Start time of do-not-disturb period
     * @param endTime End time of do-not-disturb period
     * @return The updated notification preferences
     * @throws IllegalArgumentException if userId, startTime, or endTime is null
     */
    @Transactional
    public NotificationPreference setDoNotDisturbPeriod(Long userId, LocalTime startTime, LocalTime endTime) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time cannot be null");
        }
        
        NotificationPreference preferences = getOrCreatePreferences(userId);
        
        preferences.setDoNotDisturbStart(startTime);
        preferences.setDoNotDisturbEnd(endTime);
        
        return savePreferences(preferences);
    }

    /**
     * Sets the notification frequency preference for a user.
     * This determines how often non-urgent notifications are delivered.
     *
     * @param userId The user ID
     * @param frequency The notification frequency
     * @return The updated notification preferences
     * @throws IllegalArgumentException if userId or frequency is null
     */
    @Transactional
    public NotificationPreference setNotificationFrequency(Long userId, NotificationFrequency frequency) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (frequency == null) {
            throw new IllegalArgumentException("Notification frequency cannot be null");
        }
        
        NotificationPreference preferences = getOrCreatePreferences(userId);
        
        preferences.setFrequency(frequency);
        
        return savePreferences(preferences);
    }

    /**
     * Creates default notification preferences for a new user.
     * By default, email and in-app notifications are enabled, while SMS is disabled.
     *
     * @param userId The user ID
     * @return The created notification preferences
     * @throws IllegalArgumentException if userId is null
     */
    @Transactional
    public NotificationPreference createDefaultPreferences(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Check if preferences already exist
        if (notificationPreferenceRepository.existsByUserId(userId)) {
            logger.info("Preferences already exist for user {}, returning existing preferences", userId);
            return notificationPreferenceRepository.findByUserId(userId);
        }
        
        // Verify user exists
        try {
            if (!userService.findById(userId).isPresent()) {
                throw new IllegalArgumentException("User does not exist: " + userId);
            }
        } catch (Exception e) {
            // Handle case where user service may be unavailable
            logger.warn("Error verifying user existence: {}", e.getMessage());
            // Continue anyway, as we may want to pre-create preferences
        }
        
        NotificationPreference preferences = new NotificationPreference(userId);
        
        // Add some common notification types with default channels
        preferences.addNotificationType("ACCOUNT");
        preferences.addNotificationType("ORDER");
        preferences.addNotificationType("PROMOTION");
        preferences.addNotificationType("SYSTEM");
        
        return savePreferences(preferences);
    }
    
    /**
     * Helper method to get existing preferences or create new ones if they don't exist.
     *
     * @param userId The user ID
     * @return Existing or new notification preferences
     */
    private NotificationPreference getOrCreatePreferences(Long userId) {
        NotificationPreference preferences = getPreferences(userId);
        
        if (preferences == null) {
            preferences = createDefaultPreferences(userId);
        }
        
        return preferences;
    }
}