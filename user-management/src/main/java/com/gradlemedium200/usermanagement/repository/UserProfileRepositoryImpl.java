package com.gradlemedium200.usermanagement.repository;

import com.gradlemedium200.usermanagement.model.UserProfile;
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
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of the UserProfileRepository interface.
 * Provides database operations for UserProfile entities with custom query methods.
 */
@Repository
public class UserProfileRepositoryImpl implements UserProfileRepository {

    private static final Logger logger = Logger.getLogger(UserProfileRepositoryImpl.class.getName());
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Autowired
    private JpaRepository<UserProfile, Long> jpaRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public UserProfile findByUserId(Long userId) {
        if (userId == null) {
            logger.warning("Attempted to find UserProfile with null userId");
            return null;
        }
        
        try {
            // Create a JPQL query to find profile by user ID
            TypedQuery<UserProfile> query = entityManager.createQuery(
                "SELECT p FROM UserProfile p WHERE p.user.id = :userId", 
                UserProfile.class);
            
            query.setParameter("userId", userId);
            
            // Handle potential NoResultException when user profile is not found
            return query.getSingleResult();
        } catch (NoResultException e) {
            // No profile found for the given user ID - log and return null
            logger.log(Level.FINE, "No profile found for user ID: " + userId, e);
            return null;
        } catch (Exception e) {
            // Log unexpected errors but don't expose them to calling code
            logger.log(Level.WARNING, "Error finding user profile by user ID: " + userId, e);
            // FIXME: Consider a more robust error handling strategy
            return null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserProfile findByUserUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            logger.warning("Attempted to find UserProfile with null or empty username");
            return null;
        }
        
        try {
            // Create a JPQL query that joins UserProfile with User to search by username
            TypedQuery<UserProfile> query = entityManager.createQuery(
                "SELECT p FROM UserProfile p JOIN p.user u WHERE u.username = :username", 
                UserProfile.class);
                
            query.setParameter("username", username);
            
            // Add a timeout to prevent long-running queries
            query.setHint("javax.persistence.query.timeout", 5000);
            
            return query.getSingleResult();
        } catch (NoResultException e) {
            // No profile found for the given username - log and return null
            logger.log(Level.FINE, "No profile found for username: " + username, e);
            return null;
        } catch (Exception e) {
            // Log unexpected errors
            logger.log(Level.WARNING, "Error finding user profile by username: " + username, e);
            // TODO: Consider implementing retry logic for transient database errors
            return null;
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsByUserUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Perform a count query which is more efficient than fetching the actual entity
            TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(p) FROM UserProfile p JOIN p.user u WHERE u.username = :username", 
                Long.class);
                
            query.setParameter("username", username);
            
            // If count > 0, profile exists
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error checking existence of user profile by username: " + username, e);
            // In case of error, assume profile doesn't exist
            return false;
        }
    }
    
    // JpaRepository implementation methods
    
    @Override
    public List<UserProfile> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public List<UserProfile> findAll(Sort sort) {
        return jpaRepository.findAll(sort);
    }

    @Override
    public List<UserProfile> findAllById(Iterable<Long> ids) {
        return jpaRepository.findAllById(ids);
    }

    @Override
    public <S extends UserProfile> List<S> saveAll(Iterable<S> entities) {
        return jpaRepository.saveAll(entities);
    }

    @Override
    public void flush() {
        jpaRepository.flush();
    }

    @Override
    public <S extends UserProfile> S saveAndFlush(S entity) {
        return jpaRepository.saveAndFlush(entity);
    }

    @Override
    public <S extends UserProfile> List<S> saveAllAndFlush(Iterable<S> entities) {
        return jpaRepository.saveAllAndFlush(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<UserProfile> entities) {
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
    public UserProfile getOne(Long id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public UserProfile getById(Long id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public <S extends UserProfile> List<S> findAll(Example<S> example) {
        return jpaRepository.findAll(example);
    }

    @Override
    public <S extends UserProfile> List<S> findAll(Example<S> example, Sort sort) {
        return jpaRepository.findAll(example, sort);
    }

    @Override
    public Page<UserProfile> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public <S extends UserProfile> S save(S entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<UserProfile> findById(Long id) {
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
    public void delete(UserProfile entity) {
        jpaRepository.delete(entity);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> ids) {
        jpaRepository.deleteAllById(ids);
    }

    @Override
    public void deleteAll(Iterable<? extends UserProfile> entities) {
        jpaRepository.deleteAll(entities);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }

    @Override
    public <S extends UserProfile> Optional<S> findOne(Example<S> example) {
        return jpaRepository.findOne(example);
    }

    @Override
    public <S extends UserProfile> Page<S> findAll(Example<S> example, Pageable pageable) {
        return jpaRepository.findAll(example, pageable);
    }

    @Override
    public <S extends UserProfile> long count(Example<S> example) {
        return jpaRepository.count(example);
    }

    @Override
    public <S extends UserProfile> boolean exists(Example<S> example) {
        return jpaRepository.exists(example);
    }
}