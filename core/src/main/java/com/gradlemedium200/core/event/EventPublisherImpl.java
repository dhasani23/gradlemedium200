package com.gradlemedium200.core.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Implementation of EventPublisher interface that uses Spring's ApplicationEventPublisher.
 * This class provides capabilities for both synchronous and asynchronous event publishing.
 *
 * @see EventPublisher
 */
@Component
public class EventPublisherImpl implements EventPublisher {

    /**
     * Spring's ApplicationEventPublisher for event publishing
     */
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Creates a new instance of EventPublisherImpl.
     *
     * @param applicationEventPublisher Spring's ApplicationEventPublisher for event publishing
     */
    @Autowired
    public EventPublisherImpl(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * Publishes an event synchronously.
     * The event will be processed by listeners in the current thread.
     *
     * @param event the event to publish
     */
    @Override
    public void publish(Object event) {
        if (event == null) {
            // FIXME: Consider whether to throw an exception for null events or just ignore them
            return;
        }
        
        try {
            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            // TODO: Add proper error handling and logging
            throw new RuntimeException("Failed to publish event: " + event.getClass().getSimpleName(), e);
        }
    }

    /**
     * Publishes an event asynchronously.
     * The event will be processed by listeners in a separate thread.
     * 
     * Note: This method requires @Async configuration to work properly.
     * Make sure @EnableAsync is configured at the application level.
     *
     * @param event the event to publish
     */
    @Override
    @Async
    public void publishAsync(Object event) {
        if (event == null) {
            // FIXME: Consider whether to throw an exception for null events or just ignore them
            return;
        }
        
        try {
            // Using the same applicationEventPublisher but in an async context
            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            // TODO: Implement proper exception handling for async processing
            // Since this is async, we can't just throw the exception as it won't be caught by the caller
            // Consider adding a dead letter queue or error event channel
            throw new RuntimeException("Failed to publish event asynchronously: " + event.getClass().getSimpleName(), e);
        }
    }
}