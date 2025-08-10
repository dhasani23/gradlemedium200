package com.gradlemedium200.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * UserManagementApplication is the entry point for the User Management module.
 * 
 * This Spring Boot application handles user registration, authentication, 
 * authorization, and profile management. It implements Spring Security for
 * authentication flows, user roles and permissions management, JWT token handling,
 * password encryption, and user profile CRUD operations.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
@SpringBootApplication
public class UserManagementApplication {

    /**
     * Main entry point for the Spring Boot application.
     * Initializes and runs the User Management Spring Boot application.
     *
     * @param args command line arguments passed to the application
     */
    public static void main(String[] args) {
        // Start the Spring Boot application with the given arguments
        SpringApplication.run(UserManagementApplication.class, args);
        
        // TODO: Add application startup logging
        // TODO: Consider adding application event listeners for startup/shutdown events
        
        // FIXME: Add proper configuration validation on startup
    }
}