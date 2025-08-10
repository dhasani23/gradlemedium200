package com.gradlemedium200.productcatalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gradlemedium200.productcatalog.model.Category;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Category entities.
 * 
 * This interface provides methods to interact with Category data in the database.
 * It extends Spring Data JPA's {@link JpaRepository} to leverage built-in CRUD operations
 * and custom finder methods using Spring Data's method name conventions.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Finds a category by its name.
     * 
     * @param name the name of the category to find
     * @return an Optional containing the category if found, or an empty Optional if not found
     */
    Optional<Category> findByName(String name);
    
    /**
     * Finds categories by name using a case-insensitive partial match.
     * 
     * @param name the partial name to search for
     * @return a list of categories whose names contain the given string (case-insensitive)
     */
    List<Category> findByNameContainingIgnoreCase(String name);
    
    /**
     * Finds all top-level categories (categories that have no parent category).
     * 
     * @return a list of top-level categories
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Finds all sub-categories of a given parent category.
     * 
     * @param parentCategory the parent category
     * @return a list of child categories under the specified parent
     */
    List<Category> findByParentCategory(Category parentCategory);
    
    /**
     * Finds all active or inactive categories.
     * 
     * @param active true to find active categories, false to find inactive ones
     * @return a list of categories with the specified active status
     */
    List<Category> findByActive(boolean active);
    
    /**
     * Finds all active or inactive sub-categories of a given parent category.
     * 
     * @param parentCategory the parent category
     * @param active true to find active sub-categories, false to find inactive ones
     * @return a list of child categories with the specified active status
     */
    List<Category> findByParentCategoryAndActive(Category parentCategory, boolean active);
    
    // TODO: Add method to find categories ordered by display order
    
    // FIXME: Consider adding custom query to find categories with at least one product
}