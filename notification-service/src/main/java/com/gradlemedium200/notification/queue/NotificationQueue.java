package com.gradlemedium200.notification.queue;

import com.gradlemedium200.notification.model.NotificationMessage;

/**
 * Interface for notification queuing mechanism.
 * 
 * This interface defines the contract for implementations that handle the queuing
 * of notifications within the system. It provides methods for adding, retrieving,
 * and managing notifications in a queue for asynchronous processing.
 * 
 * Implementations of this interface should ensure thread safety and proper
 * error handling for queue operations.
 */
public interface NotificationQueue {
    
    /**
     * Adds a notification to the queue for processing.
     * 
     * @param notification The notification message to be queued
     * @return true if the notification was successfully enqueued, false otherwise
     * @throws IllegalArgumentException if the notification is null or invalid
     */
    boolean enqueue(NotificationMessage notification);
    
    /**
     * Removes and returns the next notification from the queue.
     * 
     * This method should be used when processing notifications from the queue.
     * 
     * @return The next notification in the queue, or null if the queue is empty
     */
    NotificationMessage dequeue();
    
    /**
     * Returns but does not remove the next notification from the queue.
     * 
     * This method allows examining the next notification without removing it.
     * 
     * @return The next notification in the queue, or null if the queue is empty
     */
    NotificationMessage peek();
    
    /**
     * Returns the current size of the queue.
     * 
     * @return The number of notifications currently in the queue
     */
    int getQueueSize();
    
    /**
     * Requeues failed notifications for retry and returns the count of requeued items.
     * 
     * This method should identify notifications that have failed to be delivered
     * and requeue them for another delivery attempt if they are eligible for retry.
     * 
     * @return The number of notifications that were requeued for retry
     * 
     * @throws IllegalStateException if the retry operation cannot be performed
     */
    int retryFailedNotifications();
}