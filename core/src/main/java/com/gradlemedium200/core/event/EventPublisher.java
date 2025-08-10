package com.gradlemedium200.core.event;

/**
 * Interface for publishing domain events.
 * Provides methods for both synchronous and asynchronous event publishing.
 */
public interface EventPublisher {

    /**
     * Publish an event synchronously.
     *
     * @param event the event to publish
     */
    void publish(Object event);

    /**
     * Publish an event asynchronously.
     *
     * @param event the event to publish
     */
    void publishAsync(Object event);
}