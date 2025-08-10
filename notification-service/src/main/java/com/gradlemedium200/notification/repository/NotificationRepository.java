package com.gradlemedium200.notification.repository;

import com.gradlemedium200.notification.model.NotificationMessage;
import com.gradlemedium200.notification.model.NotificationStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for persisting and retrieving notification messages.
 */
@Repository
public interface NotificationRepository extends CrudRepository<NotificationMessage, String> {
    
    /**
     * Find notifications by status
     * 
     * @param status the status to filter by
     * @return list of notifications with the specified status
     */
    List<NotificationMessage> findByStatus(NotificationStatus status);
    
    /**
     * Find notifications by status and created before a specific date/time
     * 
     * @param status the status to filter by
     * @param createdBefore the maximum creation date/time
     * @return list of notifications matching the criteria
     */
    List<NotificationMessage> findByStatusAndCreatedAtBefore(NotificationStatus status, LocalDateTime createdBefore);
    
    /**
     * Find notifications by status and recipient ID
     * 
     * @param status the status to filter by
     * @param recipientId the recipient ID to filter by
     * @return list of notifications matching the criteria
     */
    List<NotificationMessage> findByStatusAndRecipientId(NotificationStatus status, String recipientId);
    
    /**
     * Find notifications with a specific status where last attempt was before a specific time
     * Used primarily for retry logic
     * 
     * @param status the status to filter by
     * @param attemptBefore the maximum last attempt date/time
     * @return list of notifications matching the criteria
     */
    List<NotificationMessage> findByStatusAndLastAttemptBefore(NotificationStatus status, LocalDateTime attemptBefore);
    
    /**
     * Count notifications by status
     * 
     * @param status the status to count
     * @return the count of notifications with the specified status
     */
    long countByStatus(NotificationStatus status);
    
    /**
     * Find notifications for a recipient ordered by creation date descending
     * 
     * @param recipientId the recipient ID to filter by
     * @return list of notifications for the recipient
     */
    List<NotificationMessage> findByRecipientIdOrderByCreatedAtDesc(String recipientId);
}