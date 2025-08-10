package com.gradlemedium200.productcatalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for the product catalog module.
 * This class centralizes exception handling across all controllers in the product catalog module,
 * providing consistent error responses to clients.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ProductNotFoundException and returns an appropriate error response with HTTP 404.
     * 
     * @param ex The ProductNotFoundException that was thrown
     * @param request The current web request
     * @return ResponseEntity containing ErrorResponse with details about the error
     */
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleProductNotFoundException(
            ProductNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = buildErrorResponse(
                ex.getMessage(),
                request,
                HttpStatus.NOT_FOUND
        );
        
        // Add more specific information about the product if available
        // This is particularly useful for client-side error handling
        if (ex.getMessage().contains("id:")) {
            errorResponse.addError("The requested product ID does not exist in the catalog");
        } else if (ex.getMessage().contains("sku:")) {
            errorResponse.addError("The requested product SKU does not exist in the catalog");
        }
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handles CategoryNotFoundException and returns an appropriate error response with HTTP 404.
     * 
     * @param ex The CategoryNotFoundException that was thrown
     * @param request The current web request
     * @return ResponseEntity containing ErrorResponse with details about the error
     */
    @ExceptionHandler(CategoryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleCategoryNotFoundException(
            CategoryNotFoundException ex, WebRequest request) {
        
        ErrorResponse errorResponse = buildErrorResponse(
                ex.getMessage(),
                request, 
                HttpStatus.NOT_FOUND
        );
        
        // Add additional context based on the type of category search that failed
        if (ex.isNameSearch()) {
            errorResponse.addError("No category exists with the name: " + ex.getCategoryName());
        } else if (ex.getCategoryId() != null) {
            errorResponse.addError("No category exists with the ID: " + ex.getCategoryId());
        }
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handles validation exceptions resulting from @Valid annotations and returns
     * detailed error messages for each validation constraint violation.
     * 
     * @param ex The MethodArgumentNotValidException that was thrown
     * @return ResponseEntity containing ErrorResponse with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        
        // Extract field-specific validation errors
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
        
        // Also capture global errors if any
        List<String> globalErrors = ex.getBindingResult()
                .getGlobalErrors()
                .stream()
                .map(error -> error.getObjectName() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
        
        errors.addAll(globalErrors);
        
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(new Date());
        errorResponse.setStatus(HttpStatus.BAD_REQUEST.value());
        errorResponse.setMessage("Validation failed");
        errorResponse.setDetails("Check 'errors' field for details");
        errorResponse.setPath(ex.getParameter().getExecutable().toGenericString());
        errorResponse.setErrors(errors);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles all uncaught exceptions and returns a generic error response.
     * This method acts as a catch-all for exceptions that aren't handled by other more specific handlers.
     * 
     * @param ex The Exception that was thrown
     * @param request The current web request
     * @return ResponseEntity containing ErrorResponse with generic error details
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> handleAllUncaughtExceptions(
            Exception ex, WebRequest request) {
        
        // Log the exception for server-side debugging
        // FIXME: Use proper logging framework instead of println
        System.err.println("Unhandled exception occurred: " + ex.getMessage());
        ex.printStackTrace();
        
        ErrorResponse errorResponse = buildErrorResponse(
                "An unexpected error occurred",
                request,
                HttpStatus.INTERNAL_SERVER_ERROR
        );
        
        // Don't expose internal exception details to the client for security reasons
        errorResponse.addError("Please contact support if the problem persists");
        
        // TODO: Add monitoring/alerting for uncaught exceptions
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Builds a standardized error response with consistent structure.
     * This is a helper method used by the various exception handlers.
     * 
     * @param message The main error message
     * @param request The web request that triggered the exception
     * @param status The HTTP status associated with the error
     * @return An ErrorResponse populated with the provided information
     */
    private ErrorResponse buildErrorResponse(String message, WebRequest request, HttpStatus status) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(new Date());
        errorResponse.setMessage(message);
        errorResponse.setStatus(status.value());
        
        // Extract request path from WebRequest if available
        String requestPath = request.getDescription(false);
        if (requestPath.startsWith("uri=")) {
            requestPath = requestPath.substring(4);
        }
        errorResponse.setPath(requestPath);
        
        // Add request details that might be helpful for troubleshooting
        errorResponse.setDetails("Request failed at " + new Date());
        
        return errorResponse;
    }
}