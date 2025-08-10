package com.gradlemedium200.usermanagement.service;

import com.gradlemedium200.usermanagement.dto.UserDTO;
import com.gradlemedium200.usermanagement.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of the UserService interface.
 * Provides user management operations.
 */
@Service
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDTO registerUser(UserDTO userDTO) {
        // Mock implementation
        userDTO.setId(1L);
        return userDTO;
    }

    @Override
    public UserDTO findByUsername(String username) {
        // Mock implementation
        if ("admin".equals(username)) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(1L);
            userDTO.setUsername("admin");
            userDTO.setEmail("admin@example.com");
            userDTO.setPassword(passwordEncoder.encode("password"));
            userDTO.setEnabled(true);
            return userDTO;
        }
        return null;
    }

    @Override
    public UserDTO findById(Long id) {
        // Mock implementation
        if (id.equals(1L)) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(1L);
            userDTO.setUsername("admin");
            userDTO.setEmail("admin@example.com");
            userDTO.setPassword(passwordEncoder.encode("password"));
            userDTO.setEnabled(true);
            return userDTO;
        }
        return null;
    }

    @Override
    public UserDTO updateUser(UserDTO userDTO) {
        // Mock implementation
        return userDTO;
    }

    @Override
    public void deleteUser(Long userId) {
        // Mock implementation
    }

    @Override
    public void assignRole(Long userId, Long roleId) {
        // Mock implementation
    }

    @Override
    public void removeRole(Long userId, Long roleId) {
        // Mock implementation
    }

    @Override
    public User findUserById(Long userId) {
        // Mock implementation
        User user = new User();
        user.setId(userId);
        user.setUsername("admin");
        return user;
    }

    @Override
    public User getUserById(Long userId) {
        // Mock implementation
        return findUserById(userId);
    }

    @Override
    public boolean usernameExists(String username) {
        // Mock implementation
        return "admin".equals(username);
    }

    @Override
    public boolean emailExists(String email) {
        // Mock implementation
        return "admin@example.com".equals(email);
    }

    @Override
    public UserDTO createUser(String username, String password, String email, String firstName, String lastName, String phone) {
        // Mock implementation
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setUsername(username);
        userDTO.setPassword(passwordEncoder.encode(password));
        userDTO.setEmail(email);
        userDTO.setFirstName(firstName);
        userDTO.setLastName(lastName);
        userDTO.setEnabled(true);
        return userDTO;
    }

    @Override
    public boolean canViewProfile(Long profileId, String username) {
        // Mock implementation
        return true;
    }

    @Override
    public Map<String, Object> getUserProfile(Long userId) {
        // Mock implementation
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", userId);
        profile.put("username", "admin");
        profile.put("email", "admin@example.com");
        profile.put("firstName", "Admin");
        profile.put("lastName", "User");
        return profile;
    }

    @Override
    public boolean canUpdateProfile(Long profileId, String username) {
        // Mock implementation
        return true;
    }

    @Override
    public Map<String, Object> updateUserProfile(Long userId, String username, String firstName, String lastName, String email, String phone, String address, String city, String state, String zip, String country, String bio) {
        // Mock implementation
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", userId);
        profile.put("username", username);
        profile.put("email", email);
        profile.put("firstName", firstName);
        profile.put("lastName", lastName);
        profile.put("phone", phone);
        profile.put("address", address);
        profile.put("city", city);
        profile.put("state", state);
        profile.put("zip", zip);
        profile.put("country", country);
        profile.put("bio", bio);
        return profile;
    }

    @Override
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        // Mock implementation
        return true;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Mock implementation
        if ("admin".equals(username)) {
            return new org.springframework.security.core.userdetails.User(
                username,
                passwordEncoder.encode("password"),
                new ArrayList<>()
            );
        }
        throw new UsernameNotFoundException("User not found: " + username);
    }
}