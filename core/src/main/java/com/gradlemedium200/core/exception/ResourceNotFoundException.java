package com.gradlemedium200.core.exception;

/**
 * Exception thrown when a requested resource is not found.
 * This exception provides information about the type of resource and the resource identifier
 * that could not be located.
 * 
 * @since 1.0
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    private final String resourceType;
    private final Object resourceId;

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     *
     * @param message the detail message (which is saved for later retrieval by the {@link #getMessage()} method)
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceType = null;
        this.resourceId = null;
    }

    /**
     * Constructs a new ResourceNotFoundException with information about the missing resource.
     * The exception message is automatically generated using the resource type and ID.
     *
     * @param resourceType the type of resource that was not found
     * @param resourceId the identifier of the resource that was not found
     */
    public ResourceNotFoundException(String resourceType, Object resourceId) {
        super(String.format("%s with id '%s' not found", resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        
        // FIXME: Handle null resourceId case properly to avoid potential NullPointerException in message formatting
    }
    
    /**
     * Returns the type of resource that was not found.
     * 
     * @return the resource type, may be null if not specified
     */
    public String getResourceType() {
        return resourceType;
    }

    /**
     * Returns the identifier of the resource that was not found.
     * 
     * @return the resource id, may be null if not specified
     */
    public Object getResourceId() {
        return resourceId;
    }
    
    // TODO: Add additional constructors to support cause and suppression options
    
    // TODO: Consider adding a builder pattern for more complex resource not found scenarios
}