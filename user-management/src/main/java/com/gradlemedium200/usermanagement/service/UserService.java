package com.gradlemedium200.usermanagement.service;

import com.gradlemedium200.usermanagement.dto.UserDTO;
import com.gradlemedium200.usermanagement.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Map;

/**
 * Interface for user management operations.
 * Provides methods for user registration, search, update, deletion, 
 * and role management.
 */
public interface UserService extends UserDetailsService {
    
    /**
     * Registers a new user in the system.
     *
     * @param userDTO User information for registration
     * @return UserDTO with generated ID and other details
     * @throws IllegalArgumentException if username or email already exists
     */
    UserDTO registerUser(UserDTO userDTO);
    
    /**
     * Finds a user by username.
     *
     * @param username Username to search for
     * @return UserDTO containing user information if found, null otherwise
     */
    UserDTO findByUsername(String username);
    
    /**
     * Finds a user by ID.
     *
     * @param id User ID to search for
     * @return UserDTO containing user information if found, null otherwise
     */
    UserDTO findById(Long id);
    
    /**
     * Updates user information.
     *
     * @param userDTO User information to update
     * @return Updated UserDTO
     * @throws IllegalArgumentException if user doesn't exist
     */
    UserDTO updateUser(UserDTO userDTO);
    
    /**
     * Deletes a user by ID.
     *
     * @param userId ID of the user to delete
     * @throws IllegalArgumentException if user doesn't exist
     */
    void deleteUser(Long userId);
    
    /**
     * Assigns a role to a user.
     *
     * @param userId ID of the user
     * @param roleId ID of the role to assign
     * @throws IllegalArgumentException if user or role doesn't exist
     */
    void assignRole(Long userId, Long roleId);
    
    /**
     * Removes a role from a user.
     *
     * @param userId ID of the user
     * @param roleId ID of the role to remove
     * @throws IllegalArgumentException if user doesn't have the role
     */
    void removeRole(Long userId, Long roleId);
    
    /**
     * Finds a user entity by ID.
     *
     * @param userId ID of the user to find
     * @return User entity if found
     */
    User findUserById(Long userId);
    
    /**
     * Gets a user entity by ID.
     *
     * @param userId ID of the user to get
     * @return User entity if found
     */
    User getUserById(Long userId);
    
    /**
     * Checks if a username exists.
     *
     * @param username Username to check
     * @return True if username exists, false otherwise
     */
    boolean usernameExists(String username);
    
    /**
     * Checks if an email exists.
     *
     * @param email Email to check
     * @return True if email exists, false otherwise
     */
    boolean emailExists(String email);
    
    /**
     * Creates a new user.
     *
     * @param username Username
     * @param password Password
     * @param email Email
     * @param firstName First name
     * @param lastName Last name
     * @param phone Phone number
     * @return Created user
     */
    UserDTO createUser(String username, String password, String email, String firstName, String lastName, String phone);
    
    /**
     * Checks if a user can view another user's profile.
     *
     * @param profileId ID of profile to view
     * @param username Username of the viewer
     * @return True if user can view profile, false otherwise
     */
    boolean canViewProfile(Long profileId, String username);
    
    /**
     * Gets a user profile.
     *
     * @param userId ID of user
     * @return User profile data
     */
    Map<String, Object> getUserProfile(Long userId);
    
    /**
     * Checks if a user can update another user's profile.
     *
     * @param profileId ID of profile to update
     * @param username Username of the updater
     * @return True if user can update profile, false otherwise
     */
    boolean canUpdateProfile(Long profileId, String username);
    
    /**
     * Updates a user profile.
     *
     * @param userId ID of user
     * @param username Username
     * @param firstName First name
     * @param lastName Last name
     * @param email Email
     * @param phone Phone number
     * @param address Address
     * @param city City
     * @param state State
     * @param zip ZIP code
     * @param country Country
     * @param bio Bio
     * @return Updated user profile
     */
    Map<String, Object> updateUserProfile(Long userId, String username, String firstName, String lastName, 
                                         String email, String phone, String address, String city, 
                                         String state, String zip, String country, String bio);
    
    /**
     * Changes a user's password.
     *
     * @param username Username
     * @param oldPassword Old password
     * @param newPassword New password
     * @return True if password was changed, false otherwise
     */
    boolean changePassword(String username, String oldPassword, String newPassword);
}