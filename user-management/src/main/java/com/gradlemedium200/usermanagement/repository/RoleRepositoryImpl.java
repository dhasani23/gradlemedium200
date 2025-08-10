package com.gradlemedium200.usermanagement.repository;

import com.gradlemedium200.usermanagement.model.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of the RoleRepository interface.
 * Provides database operations for Role entities with custom query methods.
 */
@Repository
public class RoleRepositoryImpl implements RoleRepository {

    private static final Logger logger = Logger.getLogger(RoleRepositoryImpl.class.getName());
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Autowired
    private JpaRepository<Role, Long> jpaRepository;
    
    /**
     * {@inheritDoc}
     * Finds a role by its name
     * 
     * @param name The name of the role to search for
     * @return The role with the specified name or null if not found
     */
    @Override
    public Role findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            logger.warning("Attempted to find Role with null or empty name");
            return null;
        }
        
        try {
            // Create a JPQL query to find role by name
            TypedQuery<Role> query = entityManager.createQuery(
                "SELECT r FROM Role r WHERE r.name = :name", 
                Role.class);
            
            query.setParameter("name", name);
            
            // Add a timeout to prevent long-running queries
            query.setHint("javax.persistence.query.timeout", 5000);
            
            // Handle potential NoResultException when role is not found
            return query.getSingleResult();
        } catch (NoResultException e) {
            // No role found for the given name - log and return null
            logger.log(Level.FINE, "No role found with name: " + name, e);
            return null;
        } catch (Exception e) {
            // Log unexpected errors but don't expose them to calling code
            logger.log(Level.WARNING, "Error finding role by name: " + name, e);
            // FIXME: Consider a more robust error handling strategy
            return null;
        }
    }

    /**
     * {@inheritDoc}
     * Checks if a role exists with the given name
     * 
     * @param name The name of the role to check for existence
     * @return true if a role with the given name exists, false otherwise
     */
    @Override
    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Perform a count query which is more efficient than fetching the actual entity
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(r) FROM Role r WHERE r.name = :name", 
                Long.class);
                
            query.setParameter("name", name);
            
            // If count > 0, role exists
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error checking existence of role by name: " + name, e);
            // In case of error, assume role doesn't exist
            return false;
        }
    }
    
    // JpaRepository implementation methods
    
    @Override
    public List<Role> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public List<Role> findAll(Sort sort) {
        return jpaRepository.findAll(sort);
    }

    @Override
    public List<Role> findAllById(Iterable<Long> ids) {
        return jpaRepository.findAllById(ids);
    }

    @Override
    public <S extends Role> List<S> saveAll(Iterable<S> entities) {
        return jpaRepository.saveAll(entities);
    }

    @Override
    public void flush() {
        jpaRepository.flush();
    }

    @Override
    public <S extends Role> S saveAndFlush(S entity) {
        return jpaRepository.saveAndFlush(entity);
    }

    @Override
    public <S extends Role> List<S> saveAllAndFlush(Iterable<S> entities) {
        return jpaRepository.saveAllAndFlush(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<Role> entities) {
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
    public Role getOne(Long id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public Role getById(Long id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public <S extends Role> List<S> findAll(Example<S> example) {
        return jpaRepository.findAll(example);
    }

    @Override
    public <S extends Role> List<S> findAll(Example<S> example, Sort sort) {
        return jpaRepository.findAll(example, sort);
    }

    @Override
    public Page<Role> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public <S extends Role> S save(S entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<Role> findById(Long id) {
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
    public void delete(Role entity) {
        jpaRepository.delete(entity);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        jpaRepository.deleteAllById(ids);
    }

    @Override
    public void deleteAll(Iterable<? extends Role> entities) {
        jpaRepository.deleteAll(entities);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }

    @Override
    public <S extends Role> Optional<S> findOne(Example<S> example) {
        return jpaRepository.findOne(example);
    }

    @Override
    public <S extends Role> Page<S> findAll(Example<S> example, Pageable pageable) {
        return jpaRepository.findAll(example, pageable);
    }

    @Override
    public <S extends Role> long count(Example<S> example) {
        return jpaRepository.count(example);
    }

    @Override
    public <S extends Role> boolean exists(Example<S> example) {
        return jpaRepository.exists(example);
    }
    
    /**
     * Find roles that have a specific permission
     * 
     * @param permissionId the ID of the permission
     * @return list of roles that have the specified permission
     * 
     * TODO: Implement method to find roles by permission ID
     */
    public List<Role> findByPermissionId(Long permissionId) {
        if (permissionId == null) {
            logger.warning("Attempted to find Roles with null permissionId");
            return Collections.emptyList();
        }
        
        try {
            // Create a JPQL query that joins Role with Permission collection to search by permissionId
            TypedQuery<Role> query = entityManager.createQuery(
                "SELECT r FROM Role r JOIN r.permissions p WHERE p.id = :permissionId", 
                Role.class);
                
            query.setParameter("permissionId", permissionId);
            
            return query.getResultList();
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error finding roles by permission ID: " + permissionId, e);
            // TODO: Add more sophisticated error handling with custom exceptions
            return Collections.emptyList();
        }
    }
}