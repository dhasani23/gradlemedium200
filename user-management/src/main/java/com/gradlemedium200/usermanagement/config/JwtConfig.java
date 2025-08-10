package com.gradlemedium200.usermanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for JWT token generation and validation.
 * This class holds all the necessary properties required for JWT authentication.
 * The properties are loaded from the application.properties or application.yml file
 * with the prefix 'jwt'.
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * Secret key used for signing JWT tokens.
     * Should be sufficiently long and complex for security purposes.
     */
    private String secretKey;
    
    /**
     * Token validity period in milliseconds.
     * Determines how long a JWT token remains valid after creation.
     */
    private long validityInMs;
    
    /**
     * Header name used for authorization.
     * The HTTP header that will contain the JWT token.
     */
    private String authorizationHeader;
    
    /**
     * Prefix for JWT token in the authorization header.
     * Typically "Bearer " followed by the token.
     */
    private String tokenPrefix;
    
    /**
     * Default constructor for JwtConfig.
     */
    public JwtConfig() {
        // Default constructor required for ConfigurationProperties
    }
    
    /**
     * Returns the secret key used for signing JWT tokens.
     * 
     * @return the secret key
     */
    public String getSecretKey() {
        return secretKey;
    }
    
    /**
     * Sets the secret key used for signing JWT tokens.
     * 
     * @param secretKey the secret key to set
     */
    public void setSecretKey(String secretKey) {
        if (secretKey == null || secretKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Secret key cannot be null or empty");
        }
        this.secretKey = secretKey;
    }
    
    /**
     * Returns the token validity period in milliseconds.
     * 
     * @return the validity period in milliseconds
     */
    public long getValidityInMs() {
        return validityInMs;
    }
    
    /**
     * Sets the token validity period in milliseconds.
     * 
     * @param validityInMs the validity period to set
     */
    public void setValidityInMs(long validityInMs) {
        if (validityInMs <= 0) {
            throw new IllegalArgumentException("Validity period must be positive");
        }
        this.validityInMs = validityInMs;
    }
    
    /**
     * Returns the header name used for authorization.
     * 
     * @return the authorization header name
     */
    public String getAuthorizationHeader() {
        return authorizationHeader;
    }
    
    /**
     * Sets the header name used for authorization.
     * 
     * @param authorizationHeader the authorization header name to set
     */
    public void setAuthorizationHeader(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.trim().isEmpty()) {
            throw new IllegalArgumentException("Authorization header cannot be null or empty");
        }
        this.authorizationHeader = authorizationHeader;
    }
    
    /**
     * Returns the prefix used for JWT token in header.
     * 
     * @return the token prefix
     */
    public String getTokenPrefix() {
        return tokenPrefix;
    }
    
    /**
     * Sets the prefix used for JWT token in header.
     * 
     * @param tokenPrefix the token prefix to set
     */
    public void setTokenPrefix(String tokenPrefix) {
        if (tokenPrefix == null || tokenPrefix.trim().isEmpty()) {
            throw new IllegalArgumentException("Token prefix cannot be null or empty");
        }
        this.tokenPrefix = tokenPrefix;
    }
    
    /**
     * Returns the full token prefix with space appended if not already present.
     * This is a convenience method for authentication processing.
     * 
     * @return the full token prefix ready to be used for token extraction
     */
    public String getFullTokenPrefix() {
        // FIXME: This might not handle all edge cases for different prefix formats
        if (tokenPrefix != null && !tokenPrefix.endsWith(" ")) {
            return tokenPrefix + " ";
        }
        return tokenPrefix;
    }
    
    /**
     * Validates that all required properties have been set.
     * 
     * @return true if the configuration is valid, false otherwise
     */
    public boolean isValid() {
        // TODO: Add more sophisticated validation rules if needed
        return secretKey != null && !secretKey.isEmpty() && 
               validityInMs > 0 && 
               authorizationHeader != null && !authorizationHeader.isEmpty() &&
               tokenPrefix != null && !tokenPrefix.isEmpty();
    }
}