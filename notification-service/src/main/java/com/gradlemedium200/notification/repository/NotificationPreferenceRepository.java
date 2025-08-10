package com.gradlemedium200.notification.repository;

import com.gradlemedium200.notification.model.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing notification preferences data access.
 */
@Repository
public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {
    
    /**
     * Find notification preferences for a specific user.
     *
     * @param userId the ID of the user
     * @return the notification preferences for the user, or null if not found
     */
    NotificationPreference findByUserId(Long userId);
    
    /**
     * Check if notification preferences exist for a specific user.
     *
     * @param userId the ID of the user
     * @return true if preferences exist, false otherwise
     */
    boolean existsByUserId(Long userId);
}