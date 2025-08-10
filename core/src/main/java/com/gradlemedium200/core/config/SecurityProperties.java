package com.gradlemedium200.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for security settings including JWT token configuration.
 * This class is bound to properties with the 'security' prefix in application properties.
 */
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    /**
     * Secret key used for JWT token signing.
     * Should be sufficiently complex and kept secure.
     */
    private String jwtSecret = "defaultSecretKey";

    /**
     * JWT token validity period in milliseconds.
     * Default is 3600000 ms (1 hour).
     */
    private long jwtValidityMs = 3600000;
    
    /**
     * Flag indicating whether to enable CORS.
     */
    private boolean corsEnabled = true;
    
    /**
     * Allowed origins for CORS requests.
     */
    private String allowedOrigins = "*";
    
    /**
     * URL pattern for secured endpoints.
     */
    private String securedUrlPattern = "/api/**";
    
    /**
     * URL patterns that should be accessible without authentication.
     */
    private String[] publicUrls = {"/api/auth/**", "/api/public/**"};

    /**
     * Gets the JWT secret key.
     *
     * @return the JWT secret key
     */
    public String getJwtSecret() {
        return jwtSecret;
    }

    /**
     * Sets the JWT secret key.
     *
     * @param jwtSecret the JWT secret key to set
     */
    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    /**
     * Gets the JWT token validity period in milliseconds.
     *
     * @return the JWT validity period in milliseconds
     */
    public long getJwtValidityMs() {
        return jwtValidityMs;
    }

    /**
     * Sets the JWT token validity period in milliseconds.
     *
     * @param jwtValidityMs the JWT validity period to set
     */
    public void setJwtValidityMs(long jwtValidityMs) {
        this.jwtValidityMs = jwtValidityMs;
    }

    /**
     * Checks if CORS is enabled.
     *
     * @return true if CORS is enabled, false otherwise
     */
    public boolean isCorsEnabled() {
        return corsEnabled;
    }

    /**
     * Sets whether CORS should be enabled.
     *
     * @param corsEnabled flag indicating if CORS should be enabled
     */
    public void setCorsEnabled(boolean corsEnabled) {
        this.corsEnabled = corsEnabled;
    }

    /**
     * Gets the allowed origins for CORS.
     *
     * @return allowed origins string (comma-separated)
     */
    public String getAllowedOrigins() {
        return allowedOrigins;
    }

    /**
     * Sets the allowed origins for CORS.
     *
     * @param allowedOrigins allowed origins string (comma-separated)
     */
    public void setAllowedOrigins(String allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    /**
     * Gets the URL pattern for secured endpoints.
     *
     * @return the secured URL pattern
     */
    public String getSecuredUrlPattern() {
        return securedUrlPattern;
    }

    /**
     * Sets the URL pattern for secured endpoints.
     *
     * @param securedUrlPattern the secured URL pattern to set
     */
    public void setSecuredUrlPattern(String securedUrlPattern) {
        this.securedUrlPattern = securedUrlPattern;
    }

    /**
     * Gets the URL patterns that should be accessible without authentication.
     *
     * @return array of public URL patterns
     */
    public String[] getPublicUrls() {
        return publicUrls;
    }

    /**
     * Sets the URL patterns that should be accessible without authentication.
     *
     * @param publicUrls array of public URL patterns
     */
    public void setPublicUrls(String[] publicUrls) {
        this.publicUrls = publicUrls;
    }
}