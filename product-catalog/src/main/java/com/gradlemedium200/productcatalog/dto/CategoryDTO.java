package com.gradlemedium200.productcatalog.dto;

import lombok.Data;
import java.util.List;

/**
 * Data Transfer Object for Category entities.
 * This class is used to transfer category data between different layers of the application.
 */
@Data
public class CategoryDTO {
    
    /**
     * ID of the category
     */
    private Long id;
    
    /**
     * Name of the category
     */
    private String name;
    
    /**
     * Detailed description of the category
     */
    private String description;
    
    /**
     * URL to the category image
     */
    private String imageUrl;
    
    /**
     * URL slug for the category
     */
    private String slug;
    
    /**
     * ID of the parent category
     */
    private Long parentCategoryId;
    
    /**
     * Name of the parent category
     */
    private String parentCategoryName;
    
    /**
     * List of sub-categories
     */
    private List<CategoryDTO> subCategories;
    
    /**
     * Number of products in this category
     */
    private Integer productCount;
    
    /**
     * Flag indicating if the category is active
     */
    private boolean active;
    
    /**
     * Order in which to display this category
     */
    private int displayOrder;
    
    // TODO: Add constructor for essential fields
    
    // TODO: Add validation methods if needed
    
    /**
     * Checks if this category has any sub-categories
     * 
     * @return true if this category has sub-categories, false otherwise
     */
    public boolean hasSubCategories() {
        return subCategories != null && !subCategories.isEmpty();
    }
    
    /**
     * Checks if this category is a sub-category (has a parent)
     * 
     * @return true if this category has a parent category, false otherwise
     */
    public boolean isSubCategory() {
        return parentCategoryId != null;
    }
    
    /**
     * Add a sub-category to this category
     * 
     * @param subCategory the sub-category to add
     */
    public void addSubCategory(CategoryDTO subCategory) {
        if (this.subCategories == null) {
            // FIXME: Consider using a more specific implementation like ArrayList
            throw new UnsupportedOperationException("Sub-categories list is not initialized");
        }
        this.subCategories.add(subCategory);
    }
    
    /**
     * Get the category slug.
     * 
     * @return the slug
     */
    public String getSlug() {
        return slug;
    }
    
    /**
     * Set the category slug.
     * 
     * @param slug the slug to set
     */
    public void setSlug(String slug) {
        this.slug = slug;
    }
    
    /**
     * Get the sub-categories.
     * 
     * @return the list of sub-categories
     */
    public List<CategoryDTO> getSubcategories() {
        return this.subCategories;
    }
    
    /**
     * Set the sub-categories.
     * 
     * @param subcategories the list of sub-categories to set
     */
    public void setSubcategories(List<CategoryDTO> subcategories) {
        this.subCategories = subcategories;
    }
}