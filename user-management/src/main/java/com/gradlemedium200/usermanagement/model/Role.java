package com.gradlemedium200.usermanagement.model;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity representing a role in the user management system.
 * Roles are used to group permissions and assign them to users.
 */
public class Role {
    private Long id;
    private String name;
    private String description;
    private Set<Long> permissionIds = new HashSet<>();
    
    /**
     * Default constructor
     */
    public Role() {
    }
    
    /**
     * Constructor with name
     * 
     * @param name the name of the role
     */
    public Role(String name) {
        this.name = name;
    }
    
    /**
     * Constructor with name and description
     * 
     * @param name the name of the role
     * @param description the description of the role
     */
    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    /**
     * Gets the role ID
     * 
     * @return the role ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the role ID
     * 
     * @param id the role ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the role name
     * 
     * @return the role name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the role name
     * 
     * @param name the role name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Gets the role description
     * 
     * @return the role description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Sets the role description
     * 
     * @param description the role description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets the set of permission IDs associated with this role
     * 
     * @return the set of permission IDs
     */
    public Set<Long> getPermissionIds() {
        return permissionIds;
    }
    
    /**
     * Sets the permission IDs for this role
     * 
     * @param permissionIds the set of permission IDs to set
     */
    public void setPermissionIds(Set<Long> permissionIds) {
        this.permissionIds = permissionIds != null ? permissionIds : new HashSet<>();
    }
    
    /**
     * Adds a permission ID to this role
     * 
     * @param permissionId the permission ID to add
     * @return true if the permission was added, false if it was already present
     */
    public boolean addPermission(Long permissionId) {
        return permissionIds.add(permissionId);
    }
    
    /**
     * Removes a permission ID from this role
     * 
     * @param permissionId the permission ID to remove
     * @return true if the permission was removed, false if it wasn't present
     */
    public boolean removePermission(Long permissionId) {
        return permissionIds.remove(permissionId);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return Objects.equals(id, role.id) &&
               Objects.equals(name, role.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
    
    @Override
    public String toString() {
        return "Role{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", description='" + description + '\'' +
               ", permissions=" + permissionIds.size() +
               '}';
    }
}