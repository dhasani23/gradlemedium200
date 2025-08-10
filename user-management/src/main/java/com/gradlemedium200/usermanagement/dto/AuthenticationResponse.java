package com.gradlemedium200.usermanagement.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * Data Transfer Object that encapsulates authentication response information.
 * Contains the authentication tokens and related information returned to the client
 * after successful authentication.
 */
public class AuthenticationResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Long expiresIn;
    private Date issuedAt;
    private String username;
    private String[] roles;
    
    /**
     * Default constructor required for JSON/XML serialization
     */
    public AuthenticationResponse() {
        this.tokenType = "Bearer";
    }
    
    /**
     * Constructor with minimal required fields
     * 
     * @param accessToken JWT access token
     * @param refreshToken JWT refresh token
     */
    public AuthenticationResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer";
        this.issuedAt = new Date();
    }
    
    /**
     * Complete constructor with all fields
     * 
     * @param accessToken JWT access token
     * @param refreshToken JWT refresh token
     * @param expiresIn token expiration in seconds
     * @param username the authenticated username
     * @param roles the user's roles
     */
    public AuthenticationResponse(String accessToken, String refreshToken, 
                                 Long expiresIn, String username, String[] roles) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.issuedAt = new Date();
        this.username = username;
        this.roles = roles;
    }
    
    // Getters and setters
    
    public String getAccessToken() {
        return accessToken;
    }
    
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    public String getRefreshToken() {
        return refreshToken;
    }
    
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    
    public String getTokenType() {
        return tokenType;
    }
    
    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }
    
    public Long getExpiresIn() {
        return expiresIn;
    }
    
    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
    
    public Date getIssuedAt() {
        return issuedAt;
    }
    
    public void setIssuedAt(Date issuedAt) {
        this.issuedAt = issuedAt;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String[] getRoles() {
        return roles;
    }
    
    public void setRoles(String[] roles) {
        this.roles = roles;
    }
    
    /**
     * Utility method to check if the token has expired
     * 
     * @return true if the token has expired, false otherwise
     * 
     * TODO: Implement proper token expiration calculation
     */
    public boolean hasExpired() {
        if (expiresIn == null || issuedAt == null) {
            return false;
        }
        
        long currentTimeMillis = System.currentTimeMillis();
        long expirationTimeMillis = issuedAt.getTime() + (expiresIn * 1000);
        
        return currentTimeMillis > expirationTimeMillis;
    }
}