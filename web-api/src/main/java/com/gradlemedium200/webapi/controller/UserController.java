package com.gradlemedium200.webapi.controller;

import com.gradlemedium200.usermanagement.dto.UserDTO;
import com.gradlemedium200.usermanagement.service.UserService;
import com.gradlemedium200.webapi.model.ApiResponse;
import com.gradlemedium200.webapi.model.request.LoginRequest;
import com.gradlemedium200.webapi.model.request.PasswordChangeRequest;
import com.gradlemedium200.webapi.model.request.ProfileRequest;
import com.gradlemedium200.webapi.model.request.RegisterRequest;
import com.gradlemedium200.webapi.security.ApiSecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * REST controller for user-related endpoints, handling user authentication, registration, 
 * and profile management.
 * 
 * This controller provides endpoints for users to register, login, view their profile
 * information, update their profile, and change their password.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController implements ApiController {

    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());
    private static final String API_VERSION = "v1";
    private static final String BASE_PATH = "/api/v1/users";
    
    private final UserService userService;
    private final ApiSecurityService apiSecurityService;

    /**
     * Constructor with user service and API security service.
     * 
     * @param userService Service for user operations
     * @param apiSecurityService Service for API security operations
     */
    @Autowired
    public UserController(UserService userService, ApiSecurityService apiSecurityService) {
        this.userService = userService;
        this.apiSecurityService = apiSecurityService;
    }

    /**
     * Get the API version supported by this controller.
     * 
     * @return The API version string
     */
    @Override
    public String getApiVersion() {
        return API_VERSION;
    }

    /**
     * Get the base request path for this controller.
     * 
     * @return The base path string
     */
    @Override
    public String getBasePath() {
        return BASE_PATH;
    }

    /**
     * Authenticate user and return token.
     * 
     * @param loginRequest Login credentials
     * @return Response with authentication token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            LOGGER.info("Processing login request for user: " + loginRequest.getUsername());
            
            // Authenticate user and get token
            String token = apiSecurityService.authenticate(
                    loginRequest.getUsername(), 
                    loginRequest.getPassword());
            
            if (token != null) {
                // Create response with token
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("username", loginRequest.getUsername());
                
                // Add expiry information if remember me is selected
                if (loginRequest.isRememberMe()) {
                    // For example, token valid for 30 days instead of default 1 day
                    data.put("expiresIn", 30 * 24 * 3600); // 30 days in seconds
                } else {
                    data.put("expiresIn", 24 * 3600); // 1 day in seconds
                }
                
                LOGGER.info("Login successful for user: " + loginRequest.getUsername());
                return ResponseEntity.ok(ApiResponse.success("Login successful", data));
            } else {
                LOGGER.warning("Authentication failed for user: " + loginRequest.getUsername());
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid username or password"));
            }
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception during login: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid username or password"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during login: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An unexpected error occurred"));
        }
    }

    /**
     * Register new user.
     * 
     * @param registerRequest Registration information
     * @return Response with registration result
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegisterRequest registerRequest) {
        try {
            LOGGER.info("Processing registration request for username: " + registerRequest.getUsername());
            
            // Validate request
            if (!registerRequest.passwordsMatch()) {
                LOGGER.warning("Password mismatch in registration request");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Passwords do not match"));
            }
            
            if (!registerRequest.isAcceptTerms()) {
                LOGGER.warning("Terms not accepted in registration request");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("You must accept the terms and conditions"));
            }
            
            // Check if username already exists
            if (userService.usernameExists(registerRequest.getUsername())) {
                LOGGER.warning("Username already exists: " + registerRequest.getUsername());
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error("Username already exists"));
            }
            
            // Check if email already exists
            if (userService.emailExists(registerRequest.getEmail())) {
                LOGGER.warning("Email already exists: " + registerRequest.getEmail());
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error("Email already registered"));
            }
            
            // Create user
            UserDTO userDTO = userService.createUser(
                    registerRequest.getUsername(),
                    registerRequest.getPassword(),
                    registerRequest.getEmail(),
                    registerRequest.getFirstName(),
                    registerRequest.getLastName(),
                    registerRequest.getPhoneNumber()
            );
            
            // Return success response
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userDTO.getId());
            
            LOGGER.info("Registration successful for user: " + registerRequest.getUsername());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("User registered successfully", data));
            
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid registration data: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error during registration: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An unexpected error occurred during registration"));
        }
    }

    /**
     * Get user profile information.
     * 
     * @param userId User ID
     * @return Response with user profile data
     */
    @GetMapping("/{userId}/profile")
    public ResponseEntity<ApiResponse> getUserProfile(@PathVariable Long userId) {
        try {
            LOGGER.info("Retrieving profile for user ID: " + userId);
            
            // Get current authenticated username from security context
            // FIXME: Add proper authentication check using SecurityContextHolder
            String currentUsername = ""; // Should come from SecurityContextHolder
            
            // Check if user has permission to view the profile
            if (!userService.canViewProfile(userId, currentUsername)) {
                LOGGER.warning("Unauthorized profile access attempt for user ID: " + userId);
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("You don't have permission to view this profile"));
            }
            
            // Get user profile
            Map<String, Object> profile = userService.getUserProfile(userId);
            
            if (profile != null) {
                LOGGER.info("Profile retrieved successfully for user ID: " + userId);
                return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));
            } else {
                LOGGER.warning("User not found with ID: " + userId);
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("User not found"));
            }
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception getting profile: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving profile: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An unexpected error occurred"));
        }
    }

    /**
     * Update user profile information.
     * 
     * @param userId User ID
     * @param profileRequest Updated profile information
     * @return Response with update result
     */
    @PutMapping("/{userId}/profile")
    public ResponseEntity<ApiResponse> updateUserProfile(
            @PathVariable Long userId,
            @RequestBody ProfileRequest profileRequest) {
        try {
            LOGGER.info("Updating profile for user ID: " + userId);
            
            // Get current authenticated username from security context
            // FIXME: Add proper authentication check using SecurityContextHolder
            String currentUsername = ""; // Should come from SecurityContextHolder
            
            // Check if user has permission to update the profile
            if (!userService.canUpdateProfile(userId, currentUsername)) {
                LOGGER.warning("Unauthorized profile update attempt for user ID: " + userId);
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("You don't have permission to update this profile"));
            }
            
            // Update user profile
            Map<String, Object> updatedProfile = userService.updateUserProfile(
                    userId,
                    currentUsername,
                    profileRequest.getFirstName(),
                    profileRequest.getLastName(),
                    profileRequest.getEmail(),
                    profileRequest.getPhoneNumber(),
                    profileRequest.getAddress(),
                    profileRequest.getCity(),
                    profileRequest.getState(),
                    profileRequest.getZipCode(),
                    profileRequest.getCountry(),
                    profileRequest.getBio()
            );
            
            if (updatedProfile != null) {
                LOGGER.info("Profile updated successfully for user ID: " + userId);
                return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updatedProfile));
            } else {
                LOGGER.warning("User not found with ID: " + userId);
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("User not found"));
            }
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid profile data: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception updating profile: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating profile: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An unexpected error occurred"));
        }
    }

    /**
     * Change user password.
     * 
     * @param passwordRequest Password change request with current and new passwords
     * @return Response with password change result
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@RequestBody PasswordChangeRequest passwordRequest) {
        try {
            LOGGER.info("Processing password change request");
            
            // Get current authenticated username from security context
            // FIXME: Add proper authentication check using SecurityContextHolder
            String currentUsername = ""; // Should come from SecurityContextHolder
            
            // Validate request
            if (!passwordRequest.newPasswordsMatch()) {
                LOGGER.warning("New passwords do not match in password change request");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("New passwords do not match"));
            }
            
            if (!passwordRequest.newPasswordDiffersFromCurrent()) {
                LOGGER.warning("New password same as current in password change request");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("New password must be different from current password"));
            }
            
            // TODO: Add password strength validation
            
            // Change password
            boolean changed = userService.changePassword(
                    currentUsername,
                    passwordRequest.getCurrentPassword(),
                    passwordRequest.getNewPassword()
            );
            
            if (changed) {
                LOGGER.info("Password changed successfully for user: " + currentUsername);
                return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));
            } else {
                LOGGER.warning("Failed to change password for user: " + currentUsername);
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error("Current password is incorrect"));
            }
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception changing password: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Access denied"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing password: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An unexpected error occurred"));
        }
    }
}