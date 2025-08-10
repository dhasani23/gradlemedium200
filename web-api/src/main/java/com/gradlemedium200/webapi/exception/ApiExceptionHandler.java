package com.gradlemedium200.webapi.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

/**
 * Global exception handler for the API to ensure consistent error responses across all endpoints.
 * This class intercepts exceptions thrown by controllers and converts them to standardized 
 * error response objects.
 */
@ControllerAdvice
public class ApiExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Handles ResponseStatusException specifically for not found (404) scenarios.
     *
     * @param ex the exception that was thrown
     * @param request the HTTP request during which the exception was thrown
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(ResponseStatusException ex, 
                                                               HttpServletRequest request) {
        if (ex.getStatus() == HttpStatus.NOT_FOUND) {
            logger.error("Resource not found: {}", ex.getMessage());
            ErrorResponse errorResponse = buildErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getReason() != null ? ex.getReason() : "The requested resource was not found",
                request.getRequestURI()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
        
        // If it's not a NOT_FOUND status, delegate to the general exception handler
        return handleGeneralException(ex, request);
    }

    /**
     * Handles authentication exceptions such as invalid credentials or expired sessions.
     *
     * @param ex the authentication exception
     * @param request the HTTP request during which the exception was thrown
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex, 
                                                                     HttpServletRequest request) {
        logger.error("Authentication exception: {}", ex.getMessage());
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.UNAUTHORIZED.value(),
            "Unauthorized",
            ex.getMessage(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handles access denied exceptions when a user attempts to access a resource they don't have 
     * permission for.
     *
     * @param ex the access denied exception
     * @param request the HTTP request during which the exception was thrown
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, 
                                                                   HttpServletRequest request) {
        logger.error("Access denied: {}", ex.getMessage());
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.FORBIDDEN.value(),
            "Forbidden",
            "You don't have permission to access this resource",
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    /**
     * Handles validation exceptions when request data fails validation constraints.
     *
     * @param ex the validation exception
     * @param request the HTTP request during which the exception was thrown
     * @return a ResponseEntity containing error details and validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        
        logger.error("Validation exception: {}", ex.getMessage());
        
        // Extract validation errors
        Map<String, String> validationErrors = new HashMap<>();
        
        // Java 8 compatible way to collect validation errors
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            validationErrors.put(error.getField(), error.getDefaultMessage())
        );
        
        // Create error response with validation details
        ErrorResponse errorResponse = buildErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Bad Request",
            "Validation failed",
            request.getRequestURI()
        );
        
        // Add validation errors to the error response
        errorResponse.setValidationErrors(validationErrors);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Fallback handler for all other exceptions not specifically handled.
     *
     * @param ex the exception that was thrown
     * @param request the HTTP request during which the exception was thrown
     * @return a ResponseEntity containing error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        // FIXME: Consider adding more specific exception handlers for common exceptions
        
        logger.error("Unhandled exception occurred", ex);
        
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        
        // Determine if we should expose the exception details based on environment
        // TODO: Make this configurable based on environment (dev vs prod)
        String message = "An unexpected error occurred. Please try again later.";
        
        ErrorResponse errorResponse = buildErrorResponse(
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(errorResponse, status);
    }

    /**
     * Builds a standardized error response object.
     *
     * @param status HTTP status code
     * @param error error type
     * @param message error message
     * @param path request path where the error occurred
     * @return a standardized error response object
     */
    protected ErrorResponse buildErrorResponse(int status, String error, String message, String path) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(LocalDateTime.now());
        errorResponse.setStatus(status);
        errorResponse.setError(error);
        errorResponse.setMessage(message);
        errorResponse.setPath(path);
        return errorResponse;
    }
}