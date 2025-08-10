package com.gradlemedium200.core.event;

import com.gradlemedium200.core.model.User;
import java.util.Objects;
import java.util.UUID;

/**
 * Event fired when a new user is created in the system.
 * This event contains essential information about the created user
 * and can be used by various components to react to user creation.
 * 
 * @since 1.0
 */
public class UserCreatedEvent extends DomainEvent {
    
    /**
     * ID of the created user
     */
    private final Long userId;
    
    /**
     * Username of the created user
     */
    private final String username;
    
    /**
     * Email address of the created user
     */
    private final String email;
    
    /**
     * Creates a new UserCreatedEvent with the specified user details.
     * 
     * @param user The User entity that was created
     */
    public UserCreatedEvent(User user) {
        this(user.getUsername(), user.getEmail());
    }
    
    /**
     * Creates a new UserCreatedEvent with the specified details.
     * 
     * @param userId ID of the created user
     * @param username Username of the created user
     * @param email Email of the created user
     */
    public UserCreatedEvent(Long userId, String username, String email) {
        super(UUID.randomUUID().toString(), System.currentTimeMillis(), "user-service");
        
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.username = Objects.requireNonNull(username, "username cannot be null");
        this.email = Objects.requireNonNull(email, "email cannot be null");
    }
    
    /**
     * Creates a new UserCreatedEvent with the specified details.
     * This constructor is used when the userId is not known or available.
     * 
     * @param username Username of the created user
     * @param email Email of the created user
     */
    public UserCreatedEvent(String username, String email) {
        super(UUID.randomUUID().toString(), System.currentTimeMillis(), "user-service");
        
        this.userId = null; // FIXME: Consider requiring userId or providing a way to set it later
        this.username = Objects.requireNonNull(username, "username cannot be null");
        this.email = Objects.requireNonNull(email, "email cannot be null");
    }
    
    /**
     * Returns the ID of the created user.
     * 
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Returns the username of the created user.
     * 
     * @return The username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Returns the email address of the created user.
     * 
     * @return The email address
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "UserCreatedEvent[" +
                "eventId='" + getEventId() + "', " +
                "timestamp=" + getTimestamp() + ", " +
                "source='" + getSource() + "', " +
                "userId=" + userId + ", " +
                "username='" + username + "', " +
                "email='" + email + "'" +
                "]";
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        UserCreatedEvent that = (UserCreatedEvent) o;
        
        if (!Objects.equals(userId, that.userId)) return false;
        if (!username.equals(that.username)) return false;
        return email.equals(that.email);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (userId != null ? userId.hashCode() : 0);
        result = 31 * result + username.hashCode();
        result = 31 * result + email.hashCode();
        return result;
    }
    
    // TODO: Add method to convert this event to a notification payload
    // TODO: Consider adding additional user metadata that might be useful for consumers
}