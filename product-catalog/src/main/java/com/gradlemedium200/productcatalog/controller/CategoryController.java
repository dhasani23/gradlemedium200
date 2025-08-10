package com.gradlemedium200.productcatalog.controller;

import com.gradlemedium200.productcatalog.dto.CategoryDTO;
import com.gradlemedium200.productcatalog.exception.CategoryNotFoundException;
import com.gradlemedium200.productcatalog.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller for managing category endpoints.
 * This controller handles all HTTP requests related to product categories.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Constructor for dependency injection of the category service.
     *
     * @param categoryService the service for category operations
     */
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * GET endpoint to retrieve all categories.
     *
     * @return ResponseEntity containing a list of all category DTOs
     */
    @GetMapping
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * GET endpoint to retrieve a category by ID.
     *
     * @param id the ID of the category to retrieve
     * @return ResponseEntity containing the category DTO if found
     * @throws CategoryNotFoundException if no category exists with the given ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long id) {
        return categoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    /**
     * POST endpoint to create a new category.
     *
     * @param categoryDTO the category data to create
     * @return ResponseEntity containing the created category DTO with status 201 (Created)
     */
    @PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO createdCategory = categoryService.createCategory(categoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    /**
     * PUT endpoint to update an existing category.
     *
     * @param id the ID of the category to update
     * @param categoryDTO the category data with updated values
     * @return ResponseEntity containing the updated category DTO
     * @throws CategoryNotFoundException if no category exists with the given ID
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO updatedCategory = categoryService.updateCategory(id, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }

    /**
     * DELETE endpoint to delete a category.
     *
     * @param id the ID of the category to delete
     * @return ResponseEntity with no content and status 204 (No Content) on successful deletion
     * @throws CategoryNotFoundException if no category exists with the given ID
     * @throws IllegalStateException if the category has associated products or subcategories that prevent deletion
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET endpoint to retrieve all top-level categories (categories without a parent).
     *
     * @return ResponseEntity containing a list of top-level category DTOs
     */
    @GetMapping("/top-level")
    public ResponseEntity<List<CategoryDTO>> getTopLevelCategories() {
        List<CategoryDTO> topLevelCategories = categoryService.getTopLevelCategories();
        return ResponseEntity.ok(topLevelCategories);
    }

    /**
     * GET endpoint to retrieve subcategories for a given parent category.
     *
     * @param parentId the ID of the parent category
     * @return ResponseEntity containing a list of subcategory DTOs
     * @throws CategoryNotFoundException if the parent category doesn't exist
     */
    @GetMapping("/{parentId}/subcategories")
    public ResponseEntity<List<CategoryDTO>> getSubcategories(@PathVariable Long parentId) {
        List<CategoryDTO> subcategories = categoryService.getSubcategories(parentId);
        return ResponseEntity.ok(subcategories);
    }

    /**
     * GET endpoint to retrieve the complete category hierarchy.
     * This returns all top-level categories with their nested subcategories.
     *
     * @return ResponseEntity containing a list of top-level category DTOs with populated subcategories
     */
    @GetMapping("/hierarchy")
    public ResponseEntity<List<CategoryDTO>> getCategoryHierarchy() {
        List<CategoryDTO> categoryHierarchy = categoryService.getCategoryHierarchy();
        return ResponseEntity.ok(categoryHierarchy);
    }
    
    /**
     * GET endpoint to retrieve categories by name.
     * This is a convenience method for searching categories by name.
     *
     * @param name the category name to search for
     * @return ResponseEntity containing the category DTO if found
     * @throws CategoryNotFoundException if no category exists with the given name
     * 
     * TODO: Add support for fuzzy matching and partial name searches
     */
    @GetMapping("/search")
    public ResponseEntity<CategoryDTO> getCategoryByName(@RequestParam String name) {
        return categoryService.getCategoryByName(name)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new CategoryNotFoundException(name, true));
    }
    
    /**
     * GET endpoint to retrieve all active categories.
     *
     * @return ResponseEntity containing a list of active category DTOs
     */
    @GetMapping("/active")
    public ResponseEntity<List<CategoryDTO>> getActiveCategories() {
        List<CategoryDTO> activeCategories = categoryService.getActiveCategories();
        return ResponseEntity.ok(activeCategories);
    }
    
    // FIXME: Consider adding pagination support for endpoints that return lists
    
    // TODO: Add endpoint for bulk category operations (import/export)
}