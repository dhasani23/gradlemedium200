package com.gradlemedium200.core.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Exception translator that converts various application exceptions
 * into appropriate HTTP responses with standardized error structures.
 * 
 * This class is designed to provide consistent error responses across the application
 * by translating internal exceptions into user-friendly HTTP responses.
 */
@ControllerAdvice
public class ExceptionTranslator {
    
    private static final Logger logger = LoggerFactory.getLogger(ExceptionTranslator.class);
    
    /**
     * Handles validation exceptions by returning a BAD_REQUEST response
     * with details about the validation errors.
     * 
     * @param ex The validation exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, WebRequest request) {
        logger.warn("Validation exception: {}", ex.getMessage());
        
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Validation Error",
            ex.getMessage(),
            getRequestPath(request)
        );
        
        // Add validation details if available
        if (ex.hasViolations()) {
            List<String> details = new ArrayList<>();
            for (Map.Entry<String, String> violation : ex.getViolations().entrySet()) {
                details.add(violation.getKey() + ": " + violation.getValue());
            }
            errorResponse.addDetails(details);
        }
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles resource not found exceptions by returning a NOT_FOUND response.
     * 
     * @param ex The resource not found exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        logger.warn("Resource not found: {}", ex.getMessage());
        
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.NOT_FOUND,
            "Resource Not Found",
            ex.getMessage(),
            getRequestPath(request)
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handles authentication exceptions by returning an UNAUTHORIZED response.
     * 
     * @param ex The authentication exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        logger.warn("Authentication failed: {}", ex.getMessage());
        
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.UNAUTHORIZED,
            "Authentication Failed",
            ex.getMessage(),
            getRequestPath(request)
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }
    
    /**
     * Handles authorization exceptions by returning a FORBIDDEN response.
     * 
     * @param ex The authorization exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ErrorResponse> handleAuthorizationException(AuthorizationException ex, WebRequest request) {
        logger.warn("Authorization failed: {}", ex.getMessage());
        
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.FORBIDDEN,
            "Access Denied",
            ex.getMessage(),
            getRequestPath(request)
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }
    
    /**
     * Handles business logic exceptions by returning a CONFLICT response.
     * 
     * @param ex The business exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, WebRequest request) {
        logger.warn("Business rule violation: {}", ex.getMessage());
        
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.CONFLICT,
            "Business Rule Violation",
            ex.getMessage(),
            getRequestPath(request)
        );
        
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
    
    /**
     * Fallback handler for all other exceptions.
     * Returns an INTERNAL_SERVER_ERROR response.
     * 
     * @param ex The exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        // Log the full stack trace for unexpected errors
        logger.error("Unexpected error occurred:", ex);
        
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Internal Server Error",
            "An unexpected error occurred. Please contact support if the problem persists.",
            getRequestPath(request)
        );
        
        // FIXME: Consider if we should expose detailed error messages in production
        // For development purposes, we include the exception message and stack trace
        if (isDevelopmentEnvironment()) {
            errorResponse.addDetail("Exception: " + ex.getMessage());
            errorResponse.addDetail("Stack trace: " + 
                Arrays.stream(ex.getStackTrace())
                    .limit(10)  // Limit to first 10 elements to avoid huge responses
                    .map(StackTraceElement::toString)
                    .collect(Collectors.joining("\n")));
        }
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Helper method to build a standard error response.
     * 
     * @param status HTTP status
     * @param error Error type
     * @param message Error message
     * @param path Request path
     * @return A new ErrorResponse object
     */
    private ErrorResponse buildErrorResponse(HttpStatus status, String error, String message, String path) {
        return new ErrorResponse(status.value(), error, message, path);
    }
    
    /**
     * Helper method to extract the request path from a WebRequest object.
     * 
     * @param request The web request
     * @return The request URI or "unknown" if it cannot be determined
     */
    private String getRequestPath(WebRequest request) {
        if (request instanceof ServletWebRequest) {
            HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();
            return servletRequest.getRequestURI();
        }
        // TODO: Implement a fallback mechanism for non-servlet requests
        return "unknown";
    }
    
    /**
     * Helper method to determine if the application is running in a development environment.
     * This could be enhanced to check actual Spring profiles.
     * 
     * @return true if running in development environment, false otherwise
     */
    private boolean isDevelopmentEnvironment() {
        // TODO: Replace with proper Spring profile detection
        String env = System.getProperty("spring.profiles.active", "dev");
        return "dev".equals(env) || "local".equals(env);
    }
}