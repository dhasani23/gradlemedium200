package com.gradlemedium200.productcatalog.exception;

/**
 * Exception thrown when a product cannot be found in the product catalog.
 * This exception is typically thrown when searching for products by ID, SKU,
 * or other identifiers and the requested product does not exist.
 * 
 * @since 1.0
 */
public class ProductNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    /**
     * Constructs a new ProductNotFoundException with a message containing the product ID.
     * 
     * @param id The ID of the product that was not found
     */
    public ProductNotFoundException(Long id) {
        super("Could not find product with id: " + id);
    }
    
    /**
     * Constructs a new ProductNotFoundException with a message containing the product SKU.
     * The boolean parameter is used to differentiate this constructor from the generic
     * String message constructor.
     * 
     * @param sku The SKU of the product that was not found
     * @param isSku Flag to indicate that the string parameter is a SKU (must be true)
     * @throws IllegalArgumentException if isSku is false
     */
    public ProductNotFoundException(String sku, boolean isSku) {
        super("Could not find product with sku: " + sku);
        
        // Validate that this constructor is being used correctly
        if (!isSku) {
            throw new IllegalArgumentException("The isSku parameter must be true when using this constructor");
        }
    }
    
    /**
     * Constructs a new ProductNotFoundException with the specified detail message.
     * 
     * @param message The detail message
     */
    public ProductNotFoundException(String message) {
        super(message);
    }
    
    // FIXME: Consider adding a constructor that takes a cause parameter for better exception chaining
    
    // TODO: Add methods to extract product identifiers from the exception if needed for error handling
}