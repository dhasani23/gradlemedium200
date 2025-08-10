package com.gradlemedium200.usermanagement.repository;

import com.gradlemedium200.usermanagement.model.Permission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Implementation of the PermissionRepository interface.
 * Provides methods for accessing and managing Permission entities in the database.
 */
@Repository
@Transactional(readOnly = true)
public class PermissionRepositoryImpl implements PermissionRepository {
    
    private static final Logger LOGGER = Logger.getLogger(PermissionRepositoryImpl.class.getName());
    
    // Using persistence context for custom queries
    @PersistenceContext
    private EntityManager entityManager;
    
    @Autowired
    private JpaRepository<Permission, Long> jpaRepository;
    
    /**
     * Finds a permission by its name.
     * 
     * @param name the name of the permission to find
     * @return the permission with the given name or null if not found
     */
    @Override
    @Cacheable(value = "permissionCache", key = "#name")
    public Permission findByName(String name) {
        LOGGER.fine("Finding permission by name: " + name);
        
        if (name == null || name.trim().isEmpty()) {
            LOGGER.warning("Attempted to find permission with null or empty name");
            return null;
        }
        
        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Permission> query = cb.createQuery(Permission.class);
            Root<Permission> root = query.from(Permission.class);
            
            Predicate namePredicate = cb.equal(root.get("name"), name);
            query.select(root).where(namePredicate);
            
            TypedQuery<Permission> typedQuery = entityManager.createQuery(query);
            
            // FIXME: Handle potential NonUniqueResultException if multiple permissions have the same name
            return typedQuery.getResultStream().findFirst().orElse(null);
        } catch (Exception e) {
            LOGGER.severe("Error finding permission by name: " + e.getMessage());
            // TODO: Implement proper exception handling with custom exceptions
            return null;
        }
    }
    
    /**
     * Finds a permission by resource type and action.
     * 
     * @param resourceType the type of resource this permission applies to
     * @param action the action allowed by this permission
     * @return the permission with the given resource type and action or null if not found
     */
    @Override
    public Permission findByResourceTypeAndAction(String resourceType, String action) {
        LOGGER.fine("Finding permission by resourceType: " + resourceType + " and action: " + action);
        
        if (resourceType == null || action == null) {
            LOGGER.warning("Attempted to find permission with null resourceType or action");
            return null;
        }
        
        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Permission> query = cb.createQuery(Permission.class);
            Root<Permission> root = query.from(Permission.class);
            
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("resourceType"), resourceType));
            predicates.add(cb.equal(root.get("action"), action));
            
            query.select(root).where(predicates.toArray(new Predicate[0]));
            
            TypedQuery<Permission> typedQuery = entityManager.createQuery(query);
            
            // If multiple results, return the first one
            List<Permission> results = typedQuery.getResultList();
            
            if (results.isEmpty()) {
                return null;
            } else if (results.size() > 1) {
                // TODO: Consider logging a warning when multiple results are found
                LOGGER.warning("Multiple permissions found for resourceType: " + resourceType + 
                               " and action: " + action + ". Returning first result.");
            }
            
            return results.get(0);
        } catch (Exception e) {
            LOGGER.severe("Error finding permission by resourceType and action: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Checks if a permission exists with the given name.
     * 
     * @param name the name to check for existence
     * @return true if a permission with the given name exists, false otherwise
     */
    @Override
    public boolean existsByName(String name) {
        LOGGER.fine("Checking if permission exists with name: " + name);
        
        if (name == null || name.trim().isEmpty()) {
            LOGGER.warning("Attempted to check existence of permission with null or empty name");
            return false;
        }
        
        try {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Long> query = cb.createQuery(Long.class);
            Root<Permission> root = query.from(Permission.class);
            
            query.select(cb.count(root)).where(cb.equal(root.get("name"), name));
            
            Long count = entityManager.createQuery(query).getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            LOGGER.severe("Error checking if permission exists by name: " + e.getMessage());
            return false;
        }
    }
    
    // JpaRepository implementation methods
    
    @Override
    public List<Permission> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public List<Permission> findAll(Sort sort) {
        return jpaRepository.findAll(sort);
    }

    @Override
    public List<Permission> findAllById(Iterable<Long> ids) {
        return jpaRepository.findAllById(ids);
    }

    @Override
    public <S extends Permission> List<S> saveAll(Iterable<S> entities) {
        return jpaRepository.saveAll(entities);
    }

    @Override
    public void flush() {
        jpaRepository.flush();
    }

    @Override
    public <S extends Permission> S saveAndFlush(S entity) {
        return jpaRepository.saveAndFlush(entity);
    }

    @Override
    public <S extends Permission> List<S> saveAllAndFlush(Iterable<S> entities) {
        return jpaRepository.saveAllAndFlush(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<Permission> entities) {
        jpaRepository.deleteAllInBatch(entities);
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> ids) {
        jpaRepository.deleteAllByIdInBatch(ids);
    }

    @Override
    public void deleteAllInBatch() {
        jpaRepository.deleteAllInBatch();
    }

    @Override
    public Permission getOne(Long id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public Permission getById(Long id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public <S extends Permission> List<S> findAll(Example<S> example) {
        return jpaRepository.findAll(example);
    }

    @Override
    public <S extends Permission> List<S> findAll(Example<S> example, Sort sort) {
        return jpaRepository.findAll(example, sort);
    }

    @Override
    public Page<Permission> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public <S extends Permission> S save(S entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<Permission> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void delete(Permission entity) {
        jpaRepository.delete(entity);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        jpaRepository.deleteAllById(ids);
    }

    @Override
    public void deleteAll(Iterable<? extends Permission> entities) {
        jpaRepository.deleteAll(entities);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }

    @Override
    public <S extends Permission> Optional<S> findOne(Example<S> example) {
        return jpaRepository.findOne(example);
    }

    @Override
    public <S extends Permission> Page<S> findAll(Example<S> example, Pageable pageable) {
        return jpaRepository.findAll(example, pageable);
    }

    @Override
    public <S extends Permission> long count(Example<S> example) {
        return jpaRepository.count(example);
    }

    @Override
    public <S extends Permission> boolean exists(Example<S> example) {
        return jpaRepository.exists(example);
    }
}