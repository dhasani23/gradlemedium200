package com.gradlemedium200.core.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Data transfer object for User entity.
 * This class is used to transfer user data between different layers of the application.
 */
public class UserDTO {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private boolean active;
    private Set<String> roles = new HashSet<>();

    /**
     * Default constructor.
     */
    public UserDTO() {
        // Default constructor required for Jackson and other data binding libraries
    }

    /**
     * Parameterized constructor.
     *
     * @param id        User ID
     * @param username  Username
     * @param email     Email address
     * @param firstName First name
     * @param lastName  Last name
     * @param active    Account status
     * @param roles     User roles
     */
    public UserDTO(Long id, String username, String email, String firstName, String lastName, boolean active, Set<String> roles) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.active = active;
        this.roles = roles != null ? roles : new HashSet<>();
    }

    /**
     * Returns the full name of the user.
     *
     * @return The full name (firstName + lastName)
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        
        if (firstName != null && !firstName.isEmpty()) {
            fullName.append(firstName);
        }
        
        if (lastName != null && !lastName.isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(lastName);
        }
        
        return fullName.toString();
    }

    /**
     * @return User ID
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id User ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return Username
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param username Username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @return Email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email Email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return First name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * @param firstName First name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * @return Last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * @param lastName Last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * @return Account status
     */
    public boolean isActive() {
        return active;
    }

    /**
     * @param active Account status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * @return User roles
     */
    public Set<String> getRoles() {
        return roles;
    }

    /**
     * @param roles User roles to set
     */
    public void setRoles(Set<String> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }

    /**
     * Add a role to the user.
     *
     * @param role Role to add
     * @return true if the role was added, false otherwise
     */
    public boolean addRole(String role) {
        if (role != null && !role.isEmpty()) {
            return roles.add(role);
        }
        return false;
    }

    /**
     * Remove a role from the user.
     *
     * @param role Role to remove
     * @return true if the role was removed, false otherwise
     */
    public boolean removeRole(String role) {
        return roles.remove(role);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        UserDTO userDTO = (UserDTO) o;
        
        return Objects.equals(id, userDTO.id) &&
               Objects.equals(username, userDTO.username) &&
               Objects.equals(email, userDTO.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, email);
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", active=" + active +
                ", roles=" + roles +
                '}';
    }
}