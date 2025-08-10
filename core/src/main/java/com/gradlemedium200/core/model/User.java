package com.gradlemedium200.core.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

/**
 * Core domain entity representing a user in the system.
 * This class handles user authentication information, personal details,
 * role-based permissions, and activity status tracking.
 */
public class User extends BaseEntity {

    // User authentication fields
    private String username;
    private String email;
    private String passwordHash;
    private String password; // Only used for DTO purposes, not persisted
    private boolean locked;
    
    // Personal information
    private String firstName;
    private String lastName;
    
    // Account status
    private boolean active;
    
    // Authorization
    private Set<String> roles;
    
    // Login tracking
    private LocalDateTime lastLoginDate;
    
    /**
     * Default constructor initializing a user with empty values
     * and an inactive status.
     */
    public User() {
        this.roles = new HashSet<>();
        this.active = false;
        this.locked = false;
    }
    
    /**
     * Parameterized constructor for creating a new user with basic information.
     *
     * @param username The unique username for the user
     * @param email The email address of the user
     * @param passwordHash The hashed password for security
     * @param firstName The user's first name
     * @param lastName The user's last name
     */
    public User(String username, String email, String passwordHash, 
                String firstName, String lastName) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.roles = new HashSet<>();
        this.active = false;
        this.locked = false;
    }

    /**
     * Returns the full name of the user by concatenating first and last name.
     *
     * @return String representing the user's full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Checks if the user has the specified role.
     *
     * @param role The role to check for
     * @return true if the user has the role, false otherwise
     */
    public boolean hasRole(String role) {
        if (role == null || roles == null) {
            return false;
        }
        return roles.contains(role);
    }
    
    /**
     * Adds a role to the user if it doesn't already exist.
     *
     * @param role The role to add
     */
    public void addRole(String role) {
        if (role == null) {
            // FIXME: Consider throwing an IllegalArgumentException instead of silently failing
            return;
        }
        
        if (roles == null) {
            roles = new HashSet<>();
        }
        
        roles.add(role);
    }
    
    /**
     * Removes a role from the user.
     *
     * @param role The role to remove
     */
    public void removeRole(String role) {
        if (role == null || roles == null) {
            return;
        }
        
        roles.remove(role);
    }
    
    /**
     * Activates the user account.
     */
    public void activate() {
        this.active = true;
    }
    
    /**
     * Deactivates the user account.
     */
    public void deactivate() {
        this.active = false;
    }
    
    /**
     * Updates the last login date to the current time.
     */
    public void updateLastLoginDate() {
        this.lastLoginDate = LocalDateTime.now();
    }
    
    // Standard getters and setters
    
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isLocked() {
        return locked;
    }
    
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }

    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o) && getId() != null) return false;
        User user = (User) o;
        
        // Username is the unique identifier for equality
        return Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return "User{" +
               "id=" + getId() +
               ", username='" + username + '\'' +
               ", email='" + email + '\'' +
               ", firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", active=" + active +
               ", locked=" + locked +
               ", roles=" + roles +
               ", lastLoginDate=" + lastLoginDate +
               '}';
    }
    
    // TODO: Implement password verification functionality
    // TODO: Add validation for email format
    // TODO: Consider adding password complexity requirements
}