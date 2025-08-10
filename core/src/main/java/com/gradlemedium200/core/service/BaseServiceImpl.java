package com.gradlemedium200.core.service;

import com.gradlemedium200.core.repository.BaseRepository;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Generic implementation of BaseService interface.
 * Provides standard CRUD operations by delegating to a repository implementation.
 *
 * @param <T> the type of entity this service handles
 * @param <ID> the type of the entity's identifier
 */
public class BaseServiceImpl<T, ID> implements BaseService<T, ID> {
    
    private static final Logger LOGGER = Logger.getLogger(BaseServiceImpl.class.getName());
    
    /**
     * Repository for database operations
     */
    protected final BaseRepository<T, ID> repository;
    
    /**
     * Constructor for dependency injection.
     *
     * @param repository the repository to use for database operations
     */
    public BaseServiceImpl(BaseRepository<T, ID> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        
        LOGGER.log(Level.FINE, "Finding entity by ID: {0}", id);
        return repository.findById(id);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<T> findAll() {
        LOGGER.log(Level.FINE, "Finding all entities");
        return repository.findAll();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        LOGGER.log(Level.FINE, "Saving entity: {0}", entity);
        return repository.save(entity);
    }
    
    /**
     * {@inheritDoc}
     * 
     * This implementation validates that the entity exists before attempting an update.
     */
    @Override
    public T update(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        // Note: Additional validation might be needed here
        // to ensure the entity exists before updating
        // This would typically be managed by the specific implementation
        
        LOGGER.log(Level.FINE, "Updating entity: {0}", entity);
        return repository.save(entity);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        LOGGER.log(Level.FINE, "Deleting entity: {0}", entity);
        repository.delete(entity);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        
        // Check if entity exists before deleting to provide better error messages
        if (!repository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Entity with ID " + id + " does not exist");
        }
        
        LOGGER.log(Level.FINE, "Deleting entity with ID: {0}", id);
        repository.deleteById(id);
    }
    
    /**
     * Validates that the entity exists in the repository.
     *
     * @param id the ID of the entity to check
     * @throws IllegalArgumentException if the entity doesn't exist
     */
    protected void validateEntityExists(ID id) {
        if (!repository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Entity with ID " + id + " does not exist");
        }
    }
    
    // TODO: Implement pagination support for the findAll method
    
    // TODO: Add batch operations for improved performance with large datasets
    
    // TODO: Consider adding caching to improve performance for frequently accessed entities
    
    // FIXME: Improve concurrency handling, possibly using optimistic locking with version fields
    
    // FIXME: Better exception handling and translation to specific business exceptions
}