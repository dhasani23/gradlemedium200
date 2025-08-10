package com.gradlemedium200.notification.queue;

import com.gradlemedium200.notification.model.NotificationMessage;

/**
 * Service interface for managing notification queuing operations
 * including enqueue, dequeue, and retry mechanisms.
 */
public interface NotificationQueueService {
    
    /**
     * Adds a notification to the queue for processing
     * 
     * @param notification the notification message to be enqueued
     * @return true if the notification was successfully added to the queue
     */
    boolean enqueue(NotificationMessage notification);
    
    /**
     * Removes and returns the next notification from the queue
     * 
     * @return the next notification message or null if queue is empty
     */
    NotificationMessage dequeue();
    
    /**
     * Returns but does not remove the next notification from the queue
     * 
     * @return the next notification message or null if queue is empty
     */
    NotificationMessage peek();
    
    /**
     * Returns the current size of the queue
     * 
     * @return the number of notifications in the queue
     */
    int getQueueSize();
    
    /**
     * Requeues failed notifications for retry and returns the count of requeued items
     * 
     * @return the number of notifications that were requeued
     */
    int retryFailedNotifications();
    
    /**
     * Processes notifications in the queue.
     */
    void processQueue();
    
    /**
     * Determines if a failed notification should be retried
     * 
     * @param notification the notification to evaluate
     * @return true if the notification should be retried
     */
    boolean shouldRetry(NotificationMessage notification);
}