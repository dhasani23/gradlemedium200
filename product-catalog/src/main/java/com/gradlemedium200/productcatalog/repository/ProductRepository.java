package com.gradlemedium200.productcatalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.productcatalog.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Product entities.
 * Provides standard CRUD operations and custom query methods for product data.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    /**
     * Finds a product by its Stock Keeping Unit (SKU).
     * 
     * @param sku The unique product SKU to search for
     * @return An Optional containing the product if found, or empty if not found
     */
    Optional<Product> findBySku(String sku);
    
    /**
     * Finds products by name using a case-insensitive partial match.
     * 
     * @param name The product name pattern to search for
     * @return List of products matching the name pattern
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Finds all products in a specific category.
     * 
     * @param category The category to filter products by
     * @return List of products belonging to the specified category
     */
    List<Product> findByCategory(Category category);
    
    /**
     * Finds all active or inactive products.
     * 
     * @param active Boolean flag to filter products by active status
     * @return List of products with the specified active status
     */
    List<Product> findByActive(boolean active);
    
    /**
     * Counts the number of products in a specific category.
     * 
     * @param category The category to count products for
     * @return The count of products in the specified category
     */
    int countByCategory(Category category);
    
    /**
     * Finds all active or inactive products in a specific category.
     * 
     * @param category The category to filter products by
     * @param active Boolean flag to filter products by active status
     * @return List of products with the specified category and active status
     */
    List<Product> findByCategoryAndActive(Category category, boolean active);
    
    /**
     * Finds the top selling products.
     * Uses native SQL query to join with order data and identify the most sold products.
     * 
     * @param limit The maximum number of products to return
     * @return List of top selling products
     */
    @Query(value = 
           "SELECT p.* FROM product p " +
           "JOIN order_item oi ON p.id = oi.product_id " +
           "GROUP BY p.id " +
           "ORDER BY SUM(oi.quantity) DESC " +
           "LIMIT :limit", 
           nativeQuery = true)
    List<Product> findTopSellingProducts(int limit);
    
    /**
     * Finds newly added products ordered by creation date.
     * 
     * @param limit The maximum number of products to return
     * @return List of newly added products
     */
    @Query(value = 
           "SELECT p.* FROM product p " +
           "WHERE p.active = true " +
           "ORDER BY p.created_date DESC " +
           "LIMIT :limit", 
           nativeQuery = true)
    List<Product> findNewArrivals(int limit);
    
    // TODO: Add method to find products with low inventory
    
    // FIXME: The findTopSellingProducts query assumes order_item table structure, 
    // which needs to be verified with the order management module
}