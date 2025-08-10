package com.gradlemedium200.core.service;

import java.util.List;
import java.util.Optional;

/**
 * Generic service interface that defines common business operations.
 * This interface provides a contract for basic CRUD operations that service 
 * implementations should provide.
 *
 * @param <T> the type of entity this service handles
 * @param <ID> the type of the entity's identifier
 */
public interface BaseService<T, ID> {
    
    /**
     * Find an entity by its ID.
     *
     * @param id the ID of the entity to find
     * @return an Optional containing the found entity, or empty if not found
     */
    Optional<T> findById(ID id);
    
    /**
     * Find all entities.
     *
     * @return a List of all entities
     */
    List<T> findAll();
    
    /**
     * Save a new entity.
     *
     * @param entity the entity to save
     * @return the saved entity, possibly with generated values
     */
    T save(T entity);
    
    /**
     * Update an existing entity.
     *
     * @param entity the entity to update
     * @return the updated entity
     * @throws IllegalArgumentException if the entity doesn't exist
     */
    T update(T entity);
    
    /**
     * Delete an entity.
     *
     * @param entity the entity to delete
     */
    void delete(T entity);
    
    /**
     * Delete an entity by its ID.
     *
     * @param id the ID of the entity to delete
     * @throws IllegalArgumentException if no entity with the given ID exists
     */
    void deleteById(ID id);
    
    // TODO: Add pagination support for findAll method
    
    // TODO: Consider adding batch operations for improved performance
    
    // FIXME: The current approach doesn't handle concurrency well
}