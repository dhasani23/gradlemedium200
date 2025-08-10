package com.gradlemedium200.usermanagement.service;

import com.gradlemedium200.usermanagement.model.Permission;

/**
 * Interface for permission management operations.
 * This service handles all permission-related functionality including CRUD operations
 * and specialized lookups based on resource types and actions.
 */
public interface PermissionService {
    
    /**
     * Creates a new permission in the system
     *
     * @param permission the permission entity to create
     * @return the created permission with generated ID
     * @throws IllegalArgumentException if the permission is null or has invalid data
     */
    Permission createPermission(Permission permission);
    
    /**
     * Finds a permission by its name
     *
     * @param name the name of the permission to find
     * @return the found permission or null if not found
     */
    Permission findByName(String name);
    
    /**
     * Finds a permission by its ID
     *
     * @param id the ID of the permission to find
     * @return the found permission or null if not found
     * @throws IllegalArgumentException if the id is null
     */
    Permission findById(Long id);
    
    /**
     * Updates an existing permission
     *
     * @param permission the permission with updated information
     * @return the updated permission
     * @throws IllegalArgumentException if the permission is null or has invalid data
     * @throws RuntimeException if the permission does not exist
     */
    Permission updatePermission(Permission permission);
    
    /**
     * Deletes a permission by its ID
     *
     * @param permissionId the ID of the permission to delete
     * @throws IllegalArgumentException if the permissionId is null
     * @throws RuntimeException if the permission does not exist
     */
    void deletePermission(Long permissionId);
    
    /**
     * Finds permissions by resource type and action
     * This is useful for checking if a specific action is allowed on a resource
     *
     * @param resourceType the type of resource
     * @param action the action to check
     * @return the matching permission or null if not found
     * @throws IllegalArgumentException if resourceType or action is null or empty
     */
    Permission findByResourceTypeAndAction(String resourceType, String action);
    
    /**
     * TODO: Add methods for batch operations like creating multiple permissions
     * TODO: Add method for checking if a permission exists
     * TODO: Add pagination support for retrieving permissions in large systems
     * 
     * FIXME: Consider adding caching mechanism for frequently accessed permissions
     */
}