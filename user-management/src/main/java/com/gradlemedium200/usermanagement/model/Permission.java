package com.gradlemedium200.usermanagement.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing granular permissions in the system.
 * This class defines the structure for permission records in the database,
 * including the resource type and allowed actions.
 */
@Entity
@Table(name = "permissions")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String name;
    
    @Column(length = 255)
    private String description;
    
    @Column(name = "resource_type", nullable = false, length = 50)
    private String resourceType;
    
    @Column(nullable = false, length = 50)
    private String action;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * Default constructor required by JPA
     */
    public Permission() {
    }
    
    /**
     * Constructs a permission with required fields
     *
     * @param name         the permission name
     * @param resourceType the resource type this permission applies to
     * @param action       the action allowed by this permission
     */
    public Permission(String name, String resourceType, String action) {
        this.name = name;
        this.resourceType = resourceType;
        this.action = action;
    }
    
    /**
     * Constructs a fully initialized permission
     *
     * @param name         the permission name
     * @param description  the permission description
     * @param resourceType the resource type this permission applies to
     * @param action       the action allowed by this permission
     */
    public Permission(String name, String description, String resourceType, String action) {
        this.name = name;
        this.description = description;
        this.resourceType = resourceType;
        this.action = action;
    }
    
    /**
     * Gets the permission ID
     *
     * @return the permission ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the permission ID
     *
     * @param id the permission ID
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the permission name
     *
     * @return the permission name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the permission name
     *
     * @param name the permission name
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the permission description
     *
     * @return the permission description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets the permission description
     *
     * @param description the permission description
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets the resource type
     *
     * @return the resource type
     */
    public String getResourceType() {
        return resourceType;
    }
    
    /**
     * Sets the resource type
     *
     * @param resourceType the resource type
     */
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
    /**
     * Gets the action
     *
     * @return the action
     */
    public String getAction() {
        return action;
    }
    
    /**
     * Sets the action
     *
     * @param action the action
     */
    public void setAction(String action) {
        this.action = action;
    }
    
    /**
     * Gets the creation timestamp
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Sets the creation timestamp
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Gets the last update timestamp
     *
     * @return the last update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Sets the last update timestamp
     *
     * @param updatedAt the last update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Automatically sets timestamps before entity persistence
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }
    
    /**
     * Automatically updates the updatedAt timestamp before entity updates
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Permission that = (Permission) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(name, that.name) &&
               Objects.equals(resourceType, that.resourceType) &&
               Objects.equals(action, that.action);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name, resourceType, action);
    }
    
    @Override
    public String toString() {
        return "Permission{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", resourceType='" + resourceType + '\'' +
               ", action='" + action + '\'' +
               '}';
    }
    
    /**
     * Utility method to create a standard permission name from resource and action
     * 
     * @param resourceType the resource type
     * @param action the action
     * @return formatted permission name
     */
    public static String createPermissionName(String resourceType, String action) {
        // TODO: Consider adding validation for resourceType and action parameters
        return resourceType.toUpperCase() + "_" + action.toUpperCase();
    }
    
    /**
     * Builder pattern implementation for Permission
     */
    public static class Builder {
        private String name;
        private String description;
        private String resourceType;
        private String action;
        
        public Builder withName(String name) {
            this.name = name;
            return this;
        }
        
        public Builder withDescription(String description) {
            this.description = description;
            return this;
        }
        
        public Builder withResourceType(String resourceType) {
            this.resourceType = resourceType;
            return this;
        }
        
        public Builder withAction(String action) {
            this.action = action;
            return this;
        }
        
        public Permission build() {
            // FIXME: Need to validate all required fields are non-null
            return new Permission(name, description, resourceType, action);
        }
    }
}