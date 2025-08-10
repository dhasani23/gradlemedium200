package com.gradlemedium200.webapi.security;

import com.gradlemedium200.usermanagement.dto.UserDTO;
import com.gradlemedium200.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of API security service for authentication and authorization of API requests.
 * This service provides functionality for authenticating users, validating tokens, and checking
 * user permissions for accessing protected resources.
 */
@Service
public class ApiSecurityServiceImpl implements ApiSecurityService {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    /**
     * Constructor with all dependencies
     *
     * @param userService          User service for user data access
     * @param jwtTokenProvider     JWT token provider for token operations
     * @param authenticationManager Spring Security authentication manager
     */
    @Autowired
    public ApiSecurityServiceImpl(UserService userService, JwtTokenProvider jwtTokenProvider, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Authenticate user and return JWT token
     *
     * @param username The username for authentication
     * @param password The password for authentication
     * @return JWT token if authentication is successful
     * @throws AuthenticationException if authentication fails
     */
    @Override
    public String authenticate(String username, String password) {
        try {
            // Attempt authentication with Spring Security
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );

            // If authentication was successful, get the user's roles for token generation
            List<String> roles = getUserRoles(username);

            // Generate JWT token
            return jwtTokenProvider.createToken(username, roles);
        } catch (AuthenticationException e) {
            // Log the authentication failure
            // FIXME: Add proper logging with appropriate log level
            throw e;
        }
    }

    /**
     * Validate the JWT token
     *
     * @param token The JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    @Override
    public boolean validateToken(String token) {
        try {
            return jwtTokenProvider.validateToken(token);
        } catch (Exception e) {
            // FIXME: Add proper exception handling and logging
            return false;
        }
    }

    /**
     * Extract username from JWT token
     *
     * @param token The JWT token to extract the username from
     * @return The username from the token
     */
    @Override
    public String getUsernameFromToken(String token) {
        return jwtTokenProvider.getUsername(token);
    }

    /**
     * Check if user has specific permission
     *
     * @param username   The username to check permissions for
     * @param permission The specific permission to check
     * @return true if the user has the permission, false otherwise
     */
    @Override
    public boolean checkPermission(String username, String permission) {
        try {
            // Get the user details from the UserService
            UserDetails userDetails = getUserDetailsFromUserService(username);
            
            if (userDetails == null) {
                return false;
            }
            
            // Check if the user has the specified permission
            return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals(permission));
            
        } catch (Exception e) {
            // TODO: Implement proper exception handling and logging
            return false;
        }
    }

    /**
     * Get user roles for token generation
     *
     * @param username The username to get roles for
     * @return List of role names
     */
    public List<String> getUserRoles(String username) {
        try {
            // Get the user details
            UserDetails userDetails = getUserDetailsFromUserService(username);
            
            if (userDetails == null) {
                return new ArrayList<>();
            }
            
            // Extract role names from authorities
            return userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            // TODO: Add proper exception handling and logging
            return new ArrayList<>();
        }
    }
    
    /**
     * Helper method to retrieve UserDetails from UserService
     * 
     * @param username The username to retrieve details for
     * @return UserDetails object or null if not found
     */
    private UserDetails getUserDetailsFromUserService(String username) {
        try {
            // This implementation may vary based on how UserService is implemented
            // Typically, we would retrieve the user and convert to UserDetails
            
            // TODO: Replace with actual implementation based on UserService
            // For now, creating a simple implementation that works with the available interface
            
            // Get user from the UserService
            UserDTO userDto = userService.findByUsername(username);
            
            if (userDto == null) {
                return null;
            }
            
            // Convert roles to GrantedAuthorities
            // This is a simplification and may need adjustment based on actual User model
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            
            // Add default role if exists
            if (userDto.getRoleIds() != null) {
                userDto.getRoleIds().forEach(roleId -> 
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + roleId))
                );
            }
            
            // If no roles exist, add a default USER role
            if (authorities.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            }
            
            return new org.springframework.security.core.userdetails.User(
                userDto.getUsername(), 
                userDto.getPassword(), 
                authorities
            );
        } catch (Exception e) {
            // TODO: Add proper exception handling and logging
            return null;
        }
    }
}