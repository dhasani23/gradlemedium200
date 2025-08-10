package com.gradlemedium200.usermanagement.service;

import com.gradlemedium200.usermanagement.model.Role;

/**
 * Interface for role management operations.
 * This service defines the core functionality for managing roles
 * within the user management system.
 */
public interface RoleService {

    /**
     * Creates a new role in the system.
     *
     * @param role the role object containing role information
     * @return the created role with assigned ID
     * @throws IllegalArgumentException if role is null or contains invalid data
     */
    Role createRole(Role role);

    /**
     * Finds a role by its unique name.
     *
     * @param name the name of the role to find
     * @return the found role, or null if no role exists with the given name
     */
    Role findByName(String name);

    /**
     * Finds a role by its unique identifier.
     *
     * @param id the ID of the role to find
     * @return the found role, or null if no role exists with the given ID
     * @throws IllegalArgumentException if id is null
     */
    Role findById(Long id);

    /**
     * Updates an existing role with new information.
     *
     * @param role the role object containing updated information
     * @return the updated role
     * @throws IllegalArgumentException if role is null or contains invalid data
     * @throws RuntimeException if the role to update does not exist
     */
    Role updateRole(Role role);

    /**
     * Deletes a role from the system.
     *
     * @param roleId the ID of the role to delete
     * @throws IllegalArgumentException if roleId is null
     * @throws RuntimeException if the role to delete does not exist
     */
    void deleteRole(Long roleId);

    /**
     * Assigns a permission to a role.
     * 
     * @param roleId the ID of the role
     * @param permissionId the ID of the permission to assign
     * @throws IllegalArgumentException if either ID is null
     * @throws RuntimeException if the role or permission does not exist
     * 
     * TODO: Consider adding bulk permission assignment for efficiency
     */
    void assignPermission(Long roleId, Long permissionId);

    /**
     * Removes a permission from a role.
     * 
     * @param roleId the ID of the role
     * @param permissionId the ID of the permission to remove
     * @throws IllegalArgumentException if either ID is null
     * @throws RuntimeException if the role or permission does not exist
     * 
     * FIXME: Current implementation may leave orphaned permissions in some edge cases
     */
    void removePermission(Long roleId, Long permissionId);
}