package com.gradlemedium200.core.event;

/**
 * Base class for all domain events in the application.
 * 
 * This class provides a foundation for domain events with common attributes
 * such as eventId, timestamp, and source. All domain events should extend
 * this class to ensure consistent behavior across the system.
 * 
 * @since 1.0
 */
public abstract class DomainEvent {
    
    /**
     * Unique identifier for the event
     */
    private final String eventId;
    
    /**
     * Timestamp when the event was created (in milliseconds since epoch)
     */
    private final long timestamp;
    
    /**
     * Source system or component that generated this event
     */
    private final String source;
    
    /**
     * Creates a new domain event with the specified parameters.
     * 
     * @param eventId   The unique identifier for this event
     * @param timestamp The timestamp when the event occurred (milliseconds since epoch)
     * @param source    The source of the event
     * @throws IllegalArgumentException if eventId or source is null or empty
     */
    protected DomainEvent(String eventId, long timestamp, String source) {
        if (eventId == null || eventId.trim().isEmpty()) {
            throw new IllegalArgumentException("Event ID cannot be null or empty");
        }
        
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source cannot be null or empty");
        }
        
        this.eventId = eventId;
        this.timestamp = timestamp;
        this.source = source;
    }
    
    /**
     * Returns the unique identifier of this event.
     * 
     * @return the event's unique identifier
     */
    public String getEventId() {
        return eventId;
    }
    
    /**
     * Returns the timestamp when this event was created.
     * 
     * @return timestamp in milliseconds since epoch
     */
    public long getTimestamp() {
        return timestamp;
    }
    
    /**
     * Returns the source system or component that generated this event.
     * 
     * @return the event source identifier
     */
    public String getSource() {
        return source;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" +
                "eventId='" + eventId + "', " +
                "timestamp=" + timestamp + ", " +
                "source='" + source + "'" +
                "]";
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        DomainEvent that = (DomainEvent) o;
        
        return timestamp == that.timestamp &&
                eventId.equals(that.eventId) &&
                source.equals(that.source);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int result = eventId.hashCode();
        result = 31 * result + (int) (timestamp ^ (timestamp >>> 32));
        result = 31 * result + source.hashCode();
        return result;
    }
}