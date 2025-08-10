package com.gradlemedium200.core.validation;

import com.gradlemedium200.core.model.Product;
import com.gradlemedium200.core.exception.ValidationException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Validator implementation for product validation.
 * 
 * This class provides validation logic for Product objects ensuring they meet
 * business requirements before they are used in business operations.
 * 
 * @author gradlemedium200
 * @since 1.0
 */
public class ProductValidator implements Validator {

    // SKU pattern: alphanumeric characters with hyphens and underscores, 5-20 characters
    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{5,20}$");
    private static final BigDecimal MIN_PRICE = BigDecimal.ZERO;
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999.99");  // Set a reasonable max price

    /**
     * Validates a product and throws a ValidationException if validation fails.
     * 
     * @param object the object to validate
     * @throws ValidationException if the product fails validation
     * @throws IllegalArgumentException if the object is not a Product
     */
    @Override
    public void validate(Object object) throws ValidationException {
        if (!(object instanceof Product)) {
            throw new IllegalArgumentException("Object must be of type Product");
        }
        
        Product product = (Product) object;
        Map<String, String> violations = new HashMap<>();
        
        // Validate name
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            violations.put("name", "Product name cannot be null or empty");
        } else if (product.getName().length() > 255) {
            violations.put("name", "Product name cannot be longer than 255 characters");
        }
        
        // Validate SKU
        try {
            validateSku(product.getSku());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }
        
        // Validate price
        try {
            validatePrice(product.getPrice());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }
        
        // Validate category
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            violations.put("category", "Product category cannot be null or empty");
        }
        
        // Validate description
        // Optional but if provided should not exceed reasonable length
        if (product.getDescription() != null && product.getDescription().length() > 2000) {
            violations.put("description", "Product description cannot exceed 2000 characters");
        }
        
        // Validate inventory
        if (product.getInventory() < 0) {
            violations.put("inventory", "Product inventory cannot be negative");
        }
        
        // If any violations were found, throw a validation exception
        if (!violations.isEmpty()) {
            throw new ValidationException("Product validation failed", violations);
        }
    }

    /**
     * Checks if a product is valid without throwing an exception.
     * 
     * @param object the object to validate
     * @return true if the product is valid, false otherwise
     * @throws IllegalArgumentException if the object is not a Product
     */
    @Override
    public boolean isValid(Object object) {
        if (!(object instanceof Product)) {
            throw new IllegalArgumentException("Object must be of type Product");
        }
        
        try {
            validate(object);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }

    /**
     * Validates a product price and throws a ValidationException if validation fails.
     * 
     * @param price the price to validate
     * @throws ValidationException if the price fails validation
     */
    public void validatePrice(BigDecimal price) throws ValidationException {
        Map<String, String> violations = new HashMap<>();
        
        if (price == null) {
            violations.put("price", "Product price cannot be null");
        } else {
            // Price must be non-negative
            if (price.compareTo(MIN_PRICE) < 0) {
                violations.put("price", "Product price cannot be negative");
            }
            
            // Price should not exceed maximum allowed value
            if (price.compareTo(MAX_PRICE) > 0) {
                violations.put("price", "Product price exceeds maximum allowed value");
            }
            
            // Check decimal places (should not have more than 2 decimal places)
            if (price.scale() > 2) {
                violations.put("price", "Product price cannot have more than 2 decimal places");
            }
        }
        
        if (!violations.isEmpty()) {
            throw new ValidationException("Price validation failed", violations);
        }
    }

    /**
     * Validates a product SKU and throws a ValidationException if validation fails.
     * 
     * @param sku the SKU to validate
     * @throws ValidationException if the SKU fails validation
     */
    public void validateSku(String sku) throws ValidationException {
        Map<String, String> violations = new HashMap<>();
        
        if (sku == null || sku.trim().isEmpty()) {
            violations.put("sku", "Product SKU cannot be null or empty");
        } else if (!SKU_PATTERN.matcher(sku).matches()) {
            violations.put("sku", "Product SKU must be 5-20 alphanumeric characters, hyphens or underscores");
        }
        
        // TODO: Add check against existing SKUs in the database to ensure uniqueness
        
        if (!violations.isEmpty()) {
            throw new ValidationException("SKU validation failed", violations);
        }
    }
}