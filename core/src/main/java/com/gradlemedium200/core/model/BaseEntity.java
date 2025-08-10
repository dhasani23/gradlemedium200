package com.gradlemedium200.core.model;

import java.time.LocalDateTime;
import javax.persistence.*;
import java.io.Serializable;

/**
 * Base class for all domain entities providing common fields and functionality.
 * This abstract class defines common attributes shared by all entities in the system
 * and provides JPA lifecycle callbacks for automatic timestamp management.
 */
@MappedSuperclass
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 50)
    private String createdBy;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Version
    @Column(name = "version")
    private Integer version;

    /**
     * Default constructor
     */
    protected BaseEntity() {
        // Default constructor required by JPA
    }

    /**
     * JPA lifecycle method called before persisting the entity.
     * Sets creation timestamp and update timestamp to current time.
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        
        // FIXME: Implement proper user context retrieval once security context is available
        if (this.createdBy == null) {
            this.createdBy = "system";
        }
        
        // Initialize version if not set
        if (this.version == null) {
            this.version = 0;
        }
    }

    /**
     * JPA lifecycle method called before updating the entity.
     * Updates the update timestamp to current time.
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        
        // FIXME: Implement proper user context retrieval once security context is available
        if (this.updatedBy == null) {
            this.updatedBy = "system";
        }
    }

    /**
     * Get the entity ID
     * @return the entity ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the entity ID
     * @param id the entity ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get creation timestamp
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Set creation timestamp
     * @param createdAt the creation timestamp to set
     */
    protected void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Get last update timestamp
     * @return the last update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Set last update timestamp
     * @param updatedAt the last update timestamp to set
     */
    protected void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Get the user who created the entity
     * @return the creator's identifier
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * Set the user who created the entity
     * @param createdBy the creator's identifier
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * Get the user who last updated the entity
     * @return the last updater's identifier
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * Set the user who last updated the entity
     * @param updatedBy the last updater's identifier
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * Get the version number used for optimistic locking
     * @return the version number
     */
    public Integer getVersion() {
        return version;
    }

    /**
     * Set the version number used for optimistic locking
     * @param version the version number to set
     */
    protected void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity)) return false;

        BaseEntity that = (BaseEntity) o;

        // If the entity is persisted, compare by ID
        if (this.id != null && that.id != null) {
            return this.id.equals(that.id);
        }
        
        // TODO: Implement proper business key equality check for unpersisted entities
        return false;
    }

    @Override
    public int hashCode() {
        // If the entity is persisted, use ID for hashCode
        if (id != null) {
            return id.hashCode();
        }
        
        // TODO: Implement proper business key hashCode for unpersisted entities
        return super.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "id=" + id +
                ", version=" + version +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}