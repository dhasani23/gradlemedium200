package com.gradlemedium200.core.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Utility class for JWT token generation and validation.
 * Provides functionality to create, validate, and extract information from JWT tokens.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
public class JwtUtils {
    
    /**
     * Secret key used for signing JWT tokens.
     * FIXME: In a production environment, this should be externalized and not hardcoded.
     */
    private static final String SECRET_KEY = "secureJwtSecretKeyWithAtLeast256BitsLengthForHS256Algorithm";
    
    /**
     * Validity period of JWT tokens in milliseconds.
     * Default: 24 hours
     */
    private static final long TOKEN_VALIDITY = 24 * 60 * 60 * 1000; // 24 hours in milliseconds
    
    /**
     * Generates a JWT token for the specified user with their roles.
     * The token includes user's roles as claims, along with issuance and expiration timestamps.
     *
     * @param username the username for which the token is generated
     * @param roles the set of roles associated with the user
     * @return JWT token as a String
     */
    public static String generateToken(String username, Set<String> roles) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * Validates if the JWT token is valid and not expired.
     *
     * @param token the JWT token to validate
     * @return true if the token is valid, false otherwise
     */
    public static boolean validateToken(String token) {
        try {
            // If parsing the token doesn't throw an exception and the token is not expired
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            // Token validation failed
            return false;
        }
    }
    
    /**
     * Extracts the username from the JWT token.
     *
     * @param token the JWT token
     * @return the username stored in the token
     */
    public static String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    /**
     * Extracts the roles from the JWT token.
     *
     * @param token the JWT token
     * @return the set of roles stored in the token
     */
    @SuppressWarnings("unchecked")
    public static Set<String> getRolesFromToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            return new HashSet<>((Set<String>) claims.get("roles", Set.class));
        } catch (Exception e) {
            // If roles cannot be extracted, return an empty set
            return new HashSet<>();
        }
    }
    
    /**
     * Extracts the expiration date from the JWT token.
     *
     * @param token the JWT token
     * @return the expiration date of the token
     */
    public static Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }
    
    /**
     * Helper method to check if a token has expired.
     *
     * @param token the JWT token
     * @return true if the token has expired, false otherwise
     */
    private static boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
    
    /**
     * Helper method to extract a specific claim from the token.
     *
     * @param token the JWT token
     * @param claimsResolver function to extract a specific claim
     * @param <T> the type of claim to extract
     * @return the extracted claim
     */
    private static <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Helper method to extract all claims from the token.
     *
     * @param token the JWT token
     * @return all claims from the token
     */
    private static Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Helper method to get the signing key for JWT operations.
     *
     * @return the signing key
     */
    private static Key getSigningKey() {
        byte[] keyBytes = SECRET_KEY.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}