package com.gradlemedium200.usermanagement.security;

import com.gradlemedium200.core.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementation of UserDetails interface from Spring Security
 * to provide core user information for authentication and authorization.
 * This class wraps the application User entity and adapts it to the Spring Security framework.
 */
public class UserDetailsImpl implements UserDetails {
    
    private static final long serialVersionUID = 1L;
    
    // The underlying user entity
    private final User user;
    
    // User authorities/permissions
    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * Constructor to create UserDetails from User entity
     *
     * @param user The user entity to wrap
     */
    public UserDetailsImpl(User user) {
        this.user = user;
        
        // Convert user roles to Spring Security authorities
        this.authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }

    /**
     * Returns the authorities granted to the user
     *
     * @return collection of authorities
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Returns the password used for authentication
     *
     * @return user's password
     */
    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    /**
     * Returns the username used for authentication
     *
     * @return user's username
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     * Indicates whether the user's account has expired
     *
     * @return true if the user's account is valid (i.e. not expired), false otherwise
     */
    @Override
    public boolean isAccountNonExpired() {
        // FIXME: Implement actual account expiration logic based on business requirements
        return true;
    }

    /**
     * Indicates whether the user's account is locked
     *
     * @return true if the user's account is not locked, false otherwise
     */
    @Override
    public boolean isAccountNonLocked() {
        return !user.isLocked();
    }

    /**
     * Indicates whether the user's credentials have expired
     *
     * @return true if the user's credentials are valid (i.e. not expired), false otherwise
     */
    @Override
    public boolean isCredentialsNonExpired() {
        // TODO: Implement credential expiration logic based on password age or other policies
        return true;
    }

    /**
     * Indicates whether the user is enabled or disabled
     *
     * @return true if the user is enabled, false otherwise
     */
    @Override
    public boolean isEnabled() {
        return user.isActive();
    }

    /**
     * Returns the underlying user entity
     *
     * @return the user entity
     */
    public User getUser() {
        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImpl that = (UserDetailsImpl) o;
        return Objects.equals(user.getId(), that.user.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(user.getId());
    }
}