package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.CategoryDTO;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing product categories.
 * This interface provides methods for performing CRUD operations on categories
 * and additional functionality for category hierarchy management.
 */
public interface CategoryService {
    
    /**
     * Retrieves all categories from the system.
     *
     * @return A list of all category DTOs
     */
    List<CategoryDTO> getAllCategories();
    
    /**
     * Retrieves a specific category by its ID.
     *
     * @param id The unique identifier of the category to retrieve
     * @return An Optional containing the category if found, or empty if not found
     */
    Optional<CategoryDTO> getCategoryById(Long id);
    
    /**
     * Creates a new product category.
     *
     * @param categoryDTO The category data transfer object containing the category details
     * @return The created category DTO with generated ID
     * @throws IllegalArgumentException if the category data is invalid
     */
    CategoryDTO createCategory(CategoryDTO categoryDTO);
    
    /**
     * Updates an existing category with new information.
     *
     * @param id The unique identifier of the category to update
     * @param categoryDTO The category data transfer object containing updated details
     * @return The updated category DTO
     * @throws IllegalArgumentException if the category data is invalid
     * @throws com.gradlemedium200.productcatalog.exception.CategoryNotFoundException if the category doesn't exist
     */
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);
    
    /**
     * Deletes a category from the system.
     *
     * @param id The unique identifier of the category to delete
     * @throws com.gradlemedium200.productcatalog.exception.CategoryNotFoundException if the category doesn't exist
     * @throws IllegalStateException if the category has associated products or subcategories that prevent deletion
     */
    void deleteCategory(Long id);
    
    /**
     * Retrieves all top-level categories (categories without a parent).
     *
     * @return A list of top-level category DTOs
     */
    List<CategoryDTO> getTopLevelCategories();
    
    /**
     * Retrieves all subcategories for a given parent category.
     *
     * @param parentId The unique identifier of the parent category
     * @return A list of subcategory DTOs
     * @throws com.gradlemedium200.productcatalog.exception.CategoryNotFoundException if the parent category doesn't exist
     */
    List<CategoryDTO> getSubcategories(Long parentId);
    
    /**
     * Retrieves a category by its name.
     *
     * @param name The name of the category to retrieve
     * @return An Optional containing the category if found, or empty if not found
     */
    Optional<CategoryDTO> getCategoryByName(String name);
    
    /**
     * Retrieves all active categories.
     *
     * @return A list of active category DTOs
     */
    List<CategoryDTO> getActiveCategories();
    
    /**
     * Retrieves the complete category hierarchy.
     * This method returns all top-level categories with their nested subcategories.
     *
     * @return A list of top-level category DTOs with populated subcategories
     */
    List<CategoryDTO> getCategoryHierarchy();
    
    // TODO: Add method for bulk category import/export
    
    // TODO: Add method for reordering categories by display order
    
    // FIXME: Consider adding pagination support for large category lists
}