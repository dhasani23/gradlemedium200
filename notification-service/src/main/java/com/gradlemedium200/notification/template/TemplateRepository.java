package com.gradlemedium200.notification.template;

import com.gradlemedium200.notification.model.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for managing notification templates.
 * Provides operations to search and retrieve NotificationTemplate entities
 * based on different criteria including name, version, active status and channel.
 * 
 * @see com.gradlemedium200.notification.model.NotificationTemplate
 */
@Repository
public interface TemplateRepository extends JpaRepository<NotificationTemplate, Long> {
    
    /**
     * Finds a template by its name.
     * If multiple templates with the same name exist, this may return any one of them.
     * Consider using findByNameAndActiveTrue() for getting the active version.
     * 
     * @param name the name of the template to find
     * @return the notification template if found, or null
     */
    NotificationTemplate findByName(String name);
    
    /**
     * Finds a specific version of a template.
     * This is useful when you need to retrieve historical versions of templates.
     * 
     * @param name the name of the template
     * @param version the version number
     * @return the notification template if found, or null
     */
    NotificationTemplate findByNameAndVersion(String name, Integer version);
    
    /**
     * Finds the active version of a template by name.
     * This is the most common way to retrieve templates for use in notifications.
     * 
     * @param name the name of the template to find
     * @return the active notification template if found, or null
     */
    NotificationTemplate findByNameAndActiveTrue(String name);
    
    /**
     * Finds templates applicable for a specific channel.
     * This query searches for templates that have the specified channel in their channels set.
     * 
     * @param channel the channel to search for
     * @return list of notification templates applicable for the specified channel
     */
    List<NotificationTemplate> findByChannelsContains(String channel);
    
    /**
     * Finds all active templates.
     * 
     * @return list of all active templates
     */
    List<NotificationTemplate> findByActiveTrue();
    
    /**
     * Finds templates that match the given name pattern.
     * Useful for searching templates by partial name match.
     * 
     * @param namePattern the pattern to match template names against
     * @return list of templates matching the name pattern
     */
    List<NotificationTemplate> findByNameContainingIgnoreCase(String namePattern);
    
    /**
     * Finds templates that were updated after a specific version.
     * This can be used to retrieve templates that have changed since a certain version.
     * 
     * @param name the name of the template
     * @param version the minimum version to check against
     * @return list of templates with version greater than the specified version
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.name = :name AND t.version > :version")
    List<NotificationTemplate> findNewerVersions(@Param("name") String name, @Param("version") Integer version);
    
    /**
     * Checks if an active template exists with the given name.
     * 
     * @param name the name of the template to check
     * @return true if an active template exists with the given name, false otherwise
     */
    boolean existsByNameAndActiveTrue(String name);
    
    /**
     * Counts the number of templates applicable for a specific channel.
     * 
     * @param channel the channel to count templates for
     * @return the count of templates applicable for the specified channel
     */
    @Query("SELECT COUNT(t) FROM NotificationTemplate t WHERE :channel MEMBER OF t.channels")
    long countByChannel(@Param("channel") String channel);
    
    // TODO: Add method to find templates by placeholder requirements
    // TODO: Add method for bulk template version management
}