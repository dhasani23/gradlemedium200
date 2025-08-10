package com.gradlemedium200.usermanagement.repository;

import com.gradlemedium200.usermanagement.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Permission entities
 * <p>
 * This repository provides CRUD operations for Permission entities and
 * additional methods for finding permissions by specific criteria.
 * </p>
 * 
 * @author gradlemedium200
 * @version 1.0
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * Finds a permission by its name
     * 
     * @param name The name of the permission to search for
     * @return The permission with the specified name or null if not found
     */
    Permission findByName(String name);
    
    /**
     * Finds a permission by resource type and action
     * <p>
     * This method is useful for retrieving permissions that apply to a specific
     * resource type and action combination, such as "USER_CREATE" or "PRODUCT_VIEW".
     * </p>
     * 
     * @param resourceType The type of resource the permission applies to
     * @param action The action allowed by the permission
     * @return The permission matching the criteria or null if not found
     */
    Permission findByResourceTypeAndAction(String resourceType, String action);
    
    /**
     * Checks if a permission exists with the given name
     * 
     * @param name The name of the permission to check for existence
     * @return true if a permission with the given name exists, false otherwise
     */
    boolean existsByName(String name);
    
    // TODO: Add method to find all permissions for a specific resource type
    
    // TODO: Consider adding method to find permissions by partial name match
    
    // FIXME: Consider adding caching for frequently accessed permissions to improve performance
}