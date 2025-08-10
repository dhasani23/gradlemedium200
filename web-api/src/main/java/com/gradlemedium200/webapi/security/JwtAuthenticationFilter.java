package com.gradlemedium200.webapi.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradlemedium200.webapi.exception.ErrorResponse;
import com.gradlemedium200.usermanagement.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * JWT authentication filter for securing API endpoints by validating JWT tokens in request headers.
 * This filter intercepts incoming requests to validate JWT tokens and set authentication in the security context.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Constructor with JWT token provider and user service.
     *
     * @param jwtTokenProvider JWT token provider for token operations
     * @param userService User service for user data access
     */
    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, UserService userService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
    }

    /**
     * Filter method to process requests and validate JWT tokens.
     * Extracts JWT token from request, validates it, and sets authentication in security context.
     *
     * @param request incoming HTTP request
     * @param response HTTP response
     * @param filterChain filter chain for request processing
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        try {
            String token = jwtTokenProvider.resolveToken(request);
            
            if (token != null && jwtTokenProvider.validateToken(token)) {
                // Token is valid, set the authentication context
                Authentication auth = jwtTokenProvider.getAuthentication(token);
                
                if (auth != null) {
                    // Set the authentication object in the security context
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    logger.debug("User '{}' authenticated successfully", 
                            auth.getPrincipal() != null ? auth.getName() : "unknown");
                }
            }
            
            // Continue with the filter chain regardless of authentication result
            // The subsequent authorization checks will determine if the request is allowed
            filterChain.doFilter(request, response);
        } catch (AuthenticationException ex) {
            // Handle any authentication exceptions
            logger.error("Authentication failed: {}", ex.getMessage());
            handleAuthenticationException(response, ex);
        } catch (Exception ex) {
            // Unexpected exceptions
            logger.error("Unexpected error during JWT authentication: {}", ex.getMessage(), ex);
            handleAuthenticationException(response, 
                    new BadCredentialsException("Authentication failed due to server error"));
        }
    }

    /**
     * Handle authentication exceptions by sending an appropriate error response.
     *
     * @param response HTTP response to send error to
     * @param ex the authentication exception that occurred
     * @throws IOException if an I/O error occurs
     */
    protected void handleAuthenticationException(HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        
        SecurityContextHolder.clearContext(); // Clear security context on authentication failure
        
        // Set response status and content type
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        
        // Create error response
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(LocalDateTime.now());
        errorResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        errorResponse.setError("Unauthorized");
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setPath("N/A"); // Path information not available in this context
        
        // Write error response as JSON
        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
}