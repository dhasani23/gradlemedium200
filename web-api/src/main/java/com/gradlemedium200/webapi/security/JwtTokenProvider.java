package com.gradlemedium200.webapi.security;

import com.gradlemedium200.core.config.SecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for JWT token generation and validation in API authentication flow.
 * Handles creation, parsing, and validation of JWT tokens for secure API access.
 */
@Component
public class JwtTokenProvider {

    private final SecurityProperties securityProperties;
    private UserDetailsService userDetailsService;
    
    private SecretKey secretKey;
    private long validityInMilliseconds;

    /**
     * Constructor with security properties.
     *
     * @param securityProperties Security properties including JWT secret and expiration
     */
    public JwtTokenProvider(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    /**
     * Initialize token provider after properties are set.
     * Encodes the secret key using Base64 for increased security.
     */
    @PostConstruct
    public void init() {
        String secret = Base64.getEncoder().encodeToString(securityProperties.getJwtSecret().getBytes());
        secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        validityInMilliseconds = securityProperties.getJwtValidityMs();
        
        // Log initialization without exposing sensitive data
        // FIXME: Add proper logging framework integration
    }

    /**
     * Create a new JWT token for the given user.
     *
     * @param username Username for which to create the token
     * @param roles List of roles assigned to the user
     * @return String containing the generated JWT token
     */
    public String createToken(String username, List<String> roles) {
        Claims claims = Jwts.claims().setSubject(username);
        claims.put("roles", roles);

        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Get Spring Security Authentication object from token.
     *
     * @param token JWT token to authenticate
     * @return Authentication object containing user details and authorities
     */
    public Authentication getAuthentication(String token) {
        String username = getUsername(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        
        return new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
    }

    /**
     * Extract username from JWT token.
     *
     * @param token JWT token from which to extract username
     * @return Username extracted from the token
     */
    public String getUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Validate token and check if it's expired.
     *
     * @param token JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            // Check if token is expired
            return !claims.getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            // TODO: Add proper exception handling and logging
            return false;
        }
    }

    /**
     * Extract token from HTTP request.
     * Looks for the token in the Authorization header with "Bearer " prefix.
     *
     * @param request HTTP request potentially containing JWT token
     * @return The token if present, null otherwise
     */
    public String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        
        return null;
    }
    
    /**
     * Sets the user details service for authentication.
     *
     * @param userDetailsService The user details service to use
     */
    public void setUserDetailsService(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }
}