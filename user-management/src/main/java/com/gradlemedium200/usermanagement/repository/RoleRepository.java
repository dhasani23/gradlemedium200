package com.gradlemedium200.usermanagement.repository;

import com.gradlemedium200.usermanagement.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Role entities
 * <p>
 * This repository provides CRUD operations for Role entities and
 * additional methods for finding roles by specific criteria.
 * </p>
 * 
 * @author gradlemedium200
 * @version 1.0
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Finds a role by its name
     * 
     * @param name The name of the role to search for
     * @return The role with the specified name or null if not found
     */
    Role findByName(String name);
    
    /**
     * Checks if a role exists with the given name
     * 
     * @param name The name of the role to check for existence
     * @return true if a role with the given name exists, false otherwise
     */
    boolean existsByName(String name);
    
    // TODO: Add method to find roles by permission ID
    
    // TODO: Consider adding method to find all roles with specific permission
    
    // FIXME: Current implementation might have performance issues with large datasets
}