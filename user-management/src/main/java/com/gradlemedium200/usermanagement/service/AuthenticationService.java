package com.gradlemedium200.usermanagement.service;

import com.gradlemedium200.usermanagement.dto.AuthenticationRequest;
import com.gradlemedium200.usermanagement.dto.AuthenticationResponse;

/**
 * Interface for authentication-related operations.
 * This service handles user authentication, token validation,
 * and token refresh functionality.
 */
public interface AuthenticationService {

    /**
     * Authenticates a user with the provided credentials.
     * 
     * @param request the authentication request containing user credentials
     * @return an authentication response containing token information if authentication is successful
     * @throws AuthenticationException if the credentials are invalid or the user doesn't exist
     */
    AuthenticationResponse authenticate(AuthenticationRequest request);
    
    /**
     * Refreshes an expired authentication token using a valid refresh token.
     * 
     * @param refreshToken the refresh token to use for generating a new access token
     * @return a new authentication response with updated token information
     * @throws InvalidTokenException if the refresh token is invalid or expired
     */
    AuthenticationResponse refreshToken(String refreshToken);
    
    /**
     * Validates whether a token is currently valid.
     * 
     * @param token the token to validate
     * @return true if the token is valid, false otherwise
     * 
     * TODO: Add more sophisticated token validation with claims and expiration checks
     */
    boolean validateToken(String token);
    
    /**
     * Revokes all active tokens for a specific user.
     * 
     * @param userId the ID of the user whose tokens should be revoked
     * @return the number of tokens revoked
     * 
     * FIXME: Currently not implemented, needs persistent token storage mechanism
     */
    // int revokeAllTokensForUser(Long userId);
}