package com.gradlemedium200.usermanagement.dto;

import java.io.Serializable;

/**
 * Data Transfer Object that encapsulates authentication request information.
 * Contains the credentials needed for user authentication.
 */
public class AuthenticationRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String username;
    private String password;
    private boolean rememberMe;
    
    /**
     * Default constructor required for JSON/XML deserialization
     */
    public AuthenticationRequest() {
    }
    
    /**
     * Constructor with essential authentication fields
     * 
     * @param username the user's username or email
     * @param password the user's password
     */
    public AuthenticationRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    /**
     * Complete constructor with all fields
     * 
     * @param username the user's username or email
     * @param password the user's password
     * @param rememberMe whether to issue a longer-lived token
     */
    public AuthenticationRequest(String username, String password, boolean rememberMe) {
        this.username = username;
        this.password = password;
        this.rememberMe = rememberMe;
    }
    
    // Getters and setters
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    @Override
    public String toString() {
        // Security: Don't expose password in logs
        return "AuthenticationRequest{" +
                "username='" + username + '\'' +
                ", rememberMe=" + rememberMe +
                ", password='[PROTECTED]'" +
                '}';
    }
}