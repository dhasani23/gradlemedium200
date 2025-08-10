package com.gradlemedium200.notification.queue;

import com.gradlemedium200.notification.model.NotificationMessage;
import com.gradlemedium200.notification.model.NotificationStatus;
import com.gradlemedium200.notification.repository.NotificationRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/**
 * Service implementation that handles queuing of notifications for reliable delivery
 * and provides retry logic for failed notifications.
 */
@Service
public class NotificationQueueServiceImpl implements NotificationQueueService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationQueueServiceImpl.class);
    
    /**
     * Queue for holding notifications pending delivery
     */
    private final Queue<NotificationMessage> notificationQueue;
    
    /**
     * Repository for persisting notification status
     */
    private final NotificationRepository notificationRepository;
    
    /**
     * Maximum number of retry attempts for failed notifications
     */
    @Value("${notification.queue.max-retries:3}")
    private int maxRetries;
    
    /**
     * Delay between retry attempts in milliseconds
     */
    @Value("${notification.queue.retry-delay-millis:60000}")
    private long retryDelayMillis;
    
    @Autowired
    public NotificationQueueServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
        this.notificationQueue = new ConcurrentLinkedQueue<>();
        logger.info("NotificationQueueService initialized with maxRetries={}, retryDelayMillis={}", 
                maxRetries, retryDelayMillis);
    }
    
    /**
     * Adds a notification to the queue for processing
     * 
     * @param notification the notification message to be enqueued
     * @return true if the notification was successfully added to the queue
     */
    @Override
    public boolean enqueue(NotificationMessage notification) {
        if (notification == null) {
            logger.warn("Attempted to enqueue null notification");
            return false;
        }
        
        try {
            // Set initial state if not already set
            if (notification.getStatus() == null) {
                notification.setStatus(NotificationStatus.PENDING); // Use PENDING instead of QUEUED
            }
            
            if (notification.getCreatedAt() == null) {
                notification.setCreatedAt(LocalDateTime.now());
            }
            
            // Save to persistent storage first
            notificationRepository.save(notification);
            
            // Then add to in-memory queue
            boolean result = notificationQueue.offer(notification);
            
            if (result) {
                logger.debug("Notification enqueued: {}", notification.getId());
            } else {
                logger.error("Failed to enqueue notification: {}", notification.getId());
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Error enqueueing notification: {}", notification.getId(), e);
            return false;
        }
    }
    
    /**
     * Removes and returns the next notification from the queue
     * 
     * @return the next notification message or null if queue is empty
     */
    @Override
    public NotificationMessage dequeue() {
        NotificationMessage notification = notificationQueue.poll();
        if (notification != null) {
            logger.debug("Notification dequeued: {}", notification.getId());
        }
        return notification;
    }
    
    /**
     * Returns but does not remove the next notification from the queue
     * 
     * @return the next notification message or null if queue is empty
     */
    @Override
    public NotificationMessage peek() {
        return notificationQueue.peek();
    }
    
    /**
     * Returns the current size of the queue
     * 
     * @return the number of notifications in the queue
     */
    @Override
    public int getQueueSize() {
        return notificationQueue.size();
    }
    
    /**
     * Requeues failed notifications for retry and returns the count of requeued items
     * 
     * @return the number of notifications that were requeued
     */
    @Override
    public int retryFailedNotifications() {
        logger.info("Searching for failed notifications to retry");
        try {
            List<NotificationMessage> failedNotifications = notificationRepository
                    .findByStatusAndLastAttemptBefore(
                            NotificationStatus.FAILED,
                            LocalDateTime.now().minusMinutes(retryDelayMillis / 60000)
                    );
            
            int retryCandidates = 0;
            
            for (NotificationMessage notification : failedNotifications) {
                if (shouldRetry(notification)) {
                    notification.setRetryCount(notification.getRetryCount() + 1);
                    notification.setStatus(NotificationStatus.PENDING); // Use PENDING instead of QUEUED
                    notification.setLastAttempt(null);
                    notificationRepository.save(notification);
                    notificationQueue.offer(notification);
                    retryCandidates++;
                } else {
                    // Mark as failed (no PERMANENTLY_FAILED in model.NotificationStatus)
                    notification.setStatus(NotificationStatus.FAILED);
                    notification.markAsFailed("Exceeded maximum retries: " + maxRetries);
                    notificationRepository.save(notification);
                }
            }
            
            logger.info("Requeued {} failed notifications for retry", retryCandidates);
            return retryCandidates;
        } catch (Exception e) {
            logger.error("Error retrying failed notifications", e);
            return 0;
        }
    }
    
    /**
     * Scheduled method that processes notifications in the queue.
     * This method is intended to be executed on a fixed schedule.
     */
    @Scheduled(fixedDelayString = "${notification.queue.process-delay-millis:5000}")
    @Override
    public void processQueue() {
        logger.debug("Processing notification queue, current size: {}", getQueueSize());
        
        // FIXME: This implementation only dequeues one notification per scheduler run
        // Consider processing in batches for better throughput
        
        NotificationMessage notification = dequeue();
        if (notification == null) {
            return;
        }
        
        try {
            // Here we would typically send the notification via a delivery service
            // This is a placeholder for actual delivery logic
            boolean deliverySuccess = sendNotification(notification);
            
            if (deliverySuccess) {
                notification.markAsDelivered();
            } else {
                notification.markAsFailed("Delivery failed");
                notification.setLastAttempt(LocalDateTime.now());
                notification.setRetryCount(notification.getRetryCount() + 1);
                
                // If should not retry, make sure it won't be picked up in retry process
                if (notification.getRetryCount() >= maxRetries) {
                    notification.markAsFailed("Exceeded maximum retries: " + maxRetries);
                }
            }
            
            notificationRepository.save(notification);
            
        } catch (Exception e) {
            logger.error("Error processing notification: {}", notification.getId(), e);
            // Ensure the notification is saved with failed status
            try {
                notification.markAsFailed("Exception during processing: " + e.getMessage());
                notification.setLastAttempt(LocalDateTime.now());
                notificationRepository.save(notification);
            } catch (Exception ex) {
                logger.error("Failed to update notification status after error", ex);
            }
        }
    }
    
    /**
     * Determines if a failed notification should be retried
     * 
     * @param notification the notification to evaluate
     * @return true if the notification should be retried
     */
    @Override
    public boolean shouldRetry(NotificationMessage notification) {
        if (notification == null) {
            return false;
        }
        
        // Don't retry if max retries exceeded
        if (notification.getRetryCount() >= maxRetries) {
            return false;
        }
        
        // Don't retry if notification is too old (24 hours as default expiry)
        // TODO: Make expiry configurable
        if (notification.getCreatedAt() != null) {
            LocalDateTime expiryTime = LocalDateTime.now().minusHours(24);
            if (notification.getCreatedAt().isBefore(expiryTime)) {
                logger.info("Not retrying expired notification: {}", notification.getId());
                return false;
            }
        }
        
        // Don't retry certain types of notifications based on priority
        // TODO: Implement more sophisticated retry logic based on notification type/priority
        
        return true;
    }
    
    /**
     * Private helper method to send the notification.
     * This would typically delegate to an actual notification delivery service.
     * 
     * @param notification the notification to send
     * @return true if delivery was successful
     */
    private boolean sendNotification(NotificationMessage notification) {
        // TODO: Implement actual notification delivery logic or delegate to a delivery service
        // This is a stub implementation
        logger.debug("Sending notification: {}", notification.getId());
        
        // Simulate some failures randomly to test retry logic
        return Math.random() > 0.3; // 70% success rate
    }
}