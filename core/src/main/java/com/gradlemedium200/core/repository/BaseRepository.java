package com.gradlemedium200.core.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface that defines common CRUD operations.
 * This interface serves as the base contract for all repositories in the system,
 * providing standard data access operations for entities.
 * 
 * @param <T> The entity type this repository manages
 * @param <ID> The type of the entity's identifier/primary key
 */
public interface BaseRepository<T, ID> {
    
    /**
     * Finds an entity by its unique identifier.
     * 
     * @param id the entity identifier
     * @return an Optional containing the found entity or empty if not found
     * @throws IllegalArgumentException if id is null
     */
    Optional<T> findById(ID id);
    
    /**
     * Retrieves all entities managed by this repository.
     * 
     * @return a List containing all entities, may be empty but never null
     */
    List<T> findAll();
    
    /**
     * Saves an entity. If the entity already exists (has an ID), it will be updated;
     * otherwise, a new entity will be created.
     * 
     * @param entity the entity to save
     * @return the saved entity, potentially with generated values like IDs
     * @throws IllegalArgumentException if entity is null
     * @throws javax.persistence.EntityExistsException if entity already exists (for create operations)
     */
    T save(T entity);
    
    /**
     * Deletes the given entity.
     * 
     * @param entity the entity to delete
     * @throws IllegalArgumentException if entity is null
     * @throws javax.persistence.EntityNotFoundException if entity doesn't exist
     */
    void delete(T entity);
    
    /**
     * Deletes an entity by its identifier.
     * 
     * @param id the entity identifier
     * @throws IllegalArgumentException if id is null
     * @throws javax.persistence.EntityNotFoundException if entity with given id doesn't exist
     */
    void deleteById(ID id);
    
    /**
     * Counts the total number of entities available.
     * 
     * @return the count of entities
     */
    long count();
    
    // TODO: Add transaction support for batch operations
    
    // TODO: Consider adding methods for pagination and sorting
    
    // FIXME: Add proper exception handling for database-specific exceptions
}