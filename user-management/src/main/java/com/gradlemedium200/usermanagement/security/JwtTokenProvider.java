package com.gradlemedium200.usermanagement.security;

import com.gradlemedium200.usermanagement.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

/**
 * Service responsible for generating and validating JWT tokens.
 * This class provides methods to create tokens based on user information,
 * validate token integrity and expiration, extract user data from tokens,
 * and resolve tokens from HTTP requests.
 */
@Service
public class JwtTokenProvider {

    private final JwtConfig jwtConfig;
    private SecretKey secretKey;

    /**
     * Constructor to initialize the token provider with JWT configuration.
     *
     * @param jwtConfig Configuration properties for JWT tokens
     */
    @Autowired
    public JwtTokenProvider(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    /**
     * Initializes the secret key by encoding it with Base64.
     * This method is called after dependency injection is complete.
     */
    @PostConstruct
    protected void init() {
        String secretKeyString = Base64.getEncoder().encodeToString(jwtConfig.getSecretKey().getBytes());
        this.secretKey = Keys.hmacShaKeyFor(secretKeyString.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a JWT token for the given username.
     *
     * @param username The username for which to generate a token
     * @return A signed JWT token
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + jwtConfig.getValidityInMs());

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Validates a JWT token.
     * Checks if the token is properly signed and not expired.
     *
     * @param token JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            // Parse the token and check if it's valid
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Log the exception for debugging purposes
            // FIXME: Add proper logging with SLF4J or Log4j
            System.err.println("Invalid JWT token: " + e.getMessage());
            return false;
        }
    }

    /**
     * Extracts the username from a JWT token.
     *
     * @param token JWT token from which to extract username
     * @return Username from the token's subject field
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    /**
     * Extracts JWT token from HTTP request.
     * Looks for the token in the Authorization header with the configured prefix.
     *
     * @param request HTTP request that may contain a JWT token
     * @return JWT token without prefix or null if not found
     */
    public String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(jwtConfig.getAuthorizationHeader());
        
        if (bearerToken != null && bearerToken.startsWith(jwtConfig.getTokenPrefix() + " ")) {
            // Remove the prefix (like "Bearer ") from the token
            return bearerToken.substring(jwtConfig.getTokenPrefix().length() + 1);
        }
        
        // TODO: Consider supporting token extraction from request parameters or cookies
        return null;
    }
}