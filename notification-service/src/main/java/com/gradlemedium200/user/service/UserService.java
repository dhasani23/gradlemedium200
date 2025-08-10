package com.gradlemedium200.user.service;

import java.util.List;
import java.util.Optional;

/**
 * Interface for user management operations.
 * This is a client-side interface to interact with the user-management service.
 */
public interface UserService {
    
    /**
     * Find a user by their ID.
     *
     * @param id the user ID
     * @return an Optional containing the user if found, empty otherwise
     */
    Optional<?> findById(Long id);
    
    /**
     * Find a user by their username.
     *
     * @param username the username
     * @return an Optional containing the user if found, empty otherwise
     */
    Optional<?> findByUsername(String username);
    
    /**
     * Find all active user IDs.
     * 
     * @return a list of active user IDs
     */
    List<Long> findAllActiveUserIds();
}