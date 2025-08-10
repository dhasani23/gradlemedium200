package com.gradlemedium200.core.repository;

import java.util.List;
import java.util.Optional;
import javax.persistence.EntityManager;
import javax.persistence.EntityNotFoundException;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 * Generic implementation of the BaseRepository interface.
 * This class provides standard CRUD operations using JPA's EntityManager.
 * 
 * @param <T> The entity type this repository manages
 * @param <ID> The type of the entity's identifier/primary key
 */
public class BaseRepositoryImpl<T, ID> implements BaseRepository<T, ID> {
    
    /**
     * JPA EntityManager for database operations
     */
    protected final EntityManager entityManager;
    
    /**
     * Class type of the entity being managed
     */
    protected final Class<T> entityClass;
    
    /**
     * Constructs a new BaseRepositoryImpl with the specified EntityManager and entity class.
     * 
     * @param entityManager the JPA EntityManager to use for database operations
     * @param entityClass the Class object representing the entity type
     */
    public BaseRepositoryImpl(EntityManager entityManager, Class<T> entityClass) {
        if (entityManager == null) {
            throw new IllegalArgumentException("EntityManager cannot be null");
        }
        if (entityClass == null) {
            throw new IllegalArgumentException("Entity class cannot be null");
        }
        this.entityManager = entityManager;
        this.entityClass = entityClass;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        
        T entity = entityManager.find(entityClass, id);
        return Optional.ofNullable(entity);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<T> findAll() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(entityClass);
        Root<T> rootEntry = cq.from(entityClass);
        CriteriaQuery<T> all = cq.select(rootEntry);
        
        TypedQuery<T> allQuery = entityManager.createQuery(all);
        return allQuery.getResultList();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        try {
            // If the entity is managed, merge it
            if (entityManager.contains(entity)) {
                return entityManager.merge(entity);
            } else {
                // Try to determine if this is an update or insert operation
                // This implementation is simplistic; a real-world scenario would 
                // use reflection to check for ID presence or other logic
                try {
                    entityManager.persist(entity);
                    return entity;
                } catch (Exception e) {
                    // FIXME: This catch-all approach is not ideal; we should differentiate between
                    // various JPA exceptions for proper handling
                    return entityManager.merge(entity);
                }
            }
        } catch (Exception e) {
            // TODO: Implement proper exception handling with logging
            throw new RuntimeException("Error saving entity: " + e.getMessage(), e);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        
        try {
            // If entity is detached, we need to reattach it first
            if (!entityManager.contains(entity)) {
                entity = entityManager.merge(entity);
            }
            entityManager.remove(entity);
        } catch (Exception e) {
            // TODO: Implement proper exception handling with logging
            throw new RuntimeException("Error deleting entity: " + e.getMessage(), e);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        
        Optional<T> entityOpt = findById(id);
        if (!entityOpt.isPresent()) {
            throw new EntityNotFoundException("Entity with id " + id + " not found");
        }
        
        delete(entityOpt.get());
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public long count() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<T> rootEntry = cq.from(entityClass);
        
        cq.select(cb.count(rootEntry));
        TypedQuery<Long> query = entityManager.createQuery(cq);
        
        return query.getSingleResult();
    }
    
    /**
     * Get the entity class managed by this repository.
     * 
     * @return the entity class
     */
    protected Class<T> getEntityClass() {
        return this.entityClass;
    }
    
    /**
     * Get the EntityManager used by this repository.
     * 
     * @return the EntityManager
     */
    protected EntityManager getEntityManager() {
        return this.entityManager;
    }
    
    /**
     * Creates a new criteria query for the entity class.
     * 
     * @return a new CriteriaQuery for the entity class
     */
    protected CriteriaQuery<T> createCriteriaQuery() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        return cb.createQuery(entityClass);
    }
    
    /**
     * Creates a new criteria builder.
     * 
     * @return a new CriteriaBuilder
     */
    protected CriteriaBuilder getCriteriaBuilder() {
        return entityManager.getCriteriaBuilder();
    }
    
    // TODO: Add support for batch operations with transaction management
    
    // TODO: Implement methods for pagination and sorting
    
    // FIXME: Improve exception handling to provide more specific error information
}