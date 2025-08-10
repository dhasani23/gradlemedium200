package com.gradlemedium200.productcatalog.exception;

/**
 * Exception thrown when a category cannot be found in the product catalog.
 * This exception is typically used in the service layer when attempting to
 * retrieve, update or delete a category that does not exist.
 * 
 * @author gradlemedium200
 * @version 1.0
 */
public class CategoryNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    
    private Long categoryId;
    private String categoryName;
    private boolean isNameSearch;

    /**
     * Constructs a new exception with a detailed message that includes the category ID.
     *
     * @param id The ID of the category that could not be found
     */
    public CategoryNotFoundException(Long id) {
        super("Category not found with id: " + id);
        this.categoryId = id;
        this.isNameSearch = false;
    }

    /**
     * Constructs a new exception with a detailed message that includes the category name.
     *
     * @param name The name of the category that could not be found
     * @param isName Flag to indicate this is a name-based search exception (always true for this constructor)
     */
    public CategoryNotFoundException(String name, boolean isName) {
        super("Category not found with name: " + name);
        this.categoryName = name;
        this.isNameSearch = true;
        
        // FIXME: The isName parameter is redundant since this constructor is specifically for name-based exceptions
        // Consider refactoring this to remove the boolean parameter in future versions
    }

    /**
     * Constructs a new exception with a custom message.
     *
     * @param message The custom message describing why the category couldn't be found
     */
    public CategoryNotFoundException(String message) {
        super(message);
        this.isNameSearch = false;
    }

    /**
     * Gets the ID of the category that was not found.
     * 
     * @return The category ID, or null if the exception wasn't created with an ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Gets the name of the category that was not found.
     * 
     * @return The category name, or null if the exception wasn't created with a name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Indicates whether this exception was thrown during a name-based search.
     * 
     * @return true if the exception occurred during a name-based search, false otherwise
     */
    public boolean isNameSearch() {
        return isNameSearch;
    }
    
    // TODO: Consider adding additional context information like timestamp or request details
}