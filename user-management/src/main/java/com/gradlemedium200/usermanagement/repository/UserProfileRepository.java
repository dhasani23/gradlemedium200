package com.gradlemedium200.usermanagement.repository;

import com.gradlemedium200.usermanagement.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for UserProfile entities.
 * Provides database operations for user profiles with custom query methods.
 * 
 * @author gradlemedium200
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    /**
     * Finds a user profile by the associated user's ID.
     * 
     * @param userId the ID of the user
     * @return the UserProfile if found, or null if not found
     */
    UserProfile findByUserId(Long userId);
    
    /**
     * Finds a user profile by the associated user's username.
     * This method allows looking up profiles without needing to know the user ID.
     * 
     * @param username the username to search for
     * @return the UserProfile if found, or null if not found
     */
    UserProfile findByUserUsername(String username);
    
    /**
     * Checks if a user profile exists for a given username.
     * This is useful for validation operations without retrieving the full entity.
     * 
     * @param username the username to check
     * @return true if a profile exists for this username, false otherwise
     */
    boolean existsByUserUsername(String username);
    
    // TODO: Add method to find profiles by name or partial name match
    
    // FIXME: Consider adding caching for frequently accessed profiles
}