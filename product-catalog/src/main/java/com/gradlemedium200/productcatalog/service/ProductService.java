package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.ProductDTO;
import com.gradlemedium200.productcatalog.model.Product;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing product operations.
 * Provides methods for product CRUD operations and various product search/filter functionalities.
 */
public interface ProductService {
    
    /**
     * Retrieves all products from the catalog.
     *
     * @return a list of all products
     */
    List<ProductDTO> getAllProducts();
    
    /**
     * Retrieves a product by its unique identifier.
     *
     * @param id the product ID
     * @return an Optional containing the product if found, or empty if not found
     */
    Optional<ProductDTO> getProductById(Long id);
    
    /**
     * Retrieves a product entity by its unique identifier.
     *
     * @param id the product ID
     * @return the Product entity if found
     * @throws java.util.NoSuchElementException if the product with the given ID does not exist
     */
    Product getProductEntityById(Long id);
    
    /**
     * Retrieves a product by its unique SKU (Stock Keeping Unit).
     *
     * @param sku the product SKU
     * @return an Optional containing the product if found, or empty if not found
     */
    Optional<ProductDTO> getProductBySku(String sku);
    
    /**
     * Creates a new product in the catalog.
     *
     * @param productDTO the product data to create
     * @return the created product with generated ID
     * @throws IllegalArgumentException if the product data is invalid
     */
    ProductDTO createProduct(ProductDTO productDTO);
    
    /**
     * Creates a new product in the catalog from a generic Object for web API compatibility.
     *
     * @param productData the product data to create as a generic object
     * @return the created product with generated ID as a generic object
     * @throws IllegalArgumentException if the product data is invalid
     */
    Object createProduct(Object productData);
    
    /**
     * Updates an existing product.
     *
     * @param id the ID of the product to update
     * @param productDTO the updated product data
     * @return the updated product
     * @throws IllegalArgumentException if the product data is invalid
     * @throws java.util.NoSuchElementException if the product with the given ID does not exist
     */
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    
    /**
     * Updates an existing product using a generic Object for web API compatibility.
     *
     * @param id the ID of the product to update
     * @param productData the updated product data as a generic object
     * @return the updated product as a generic object
     * @throws IllegalArgumentException if the product data is invalid
     * @throws java.util.NoSuchElementException if the product with the given ID does not exist
     */
    Object updateProduct(Long id, Object productData);
    
    /**
     * Deletes a product from the catalog.
     *
     * @param id the ID of the product to delete
     * @throws java.util.NoSuchElementException if the product with the given ID does not exist
     */
    void deleteProduct(Long id);
    
    /**
     * Retrieves all products belonging to a specific category.
     *
     * @param categoryId the category ID to filter by
     * @return a list of products in the specified category
     */
    List<ProductDTO> getProductsByCategory(Long categoryId);
    
    /**
     * Searches for products by name.
     * The search is typically case-insensitive and may include partial matches.
     *
     * @param name the product name to search for
     * @return a list of products matching the search criteria
     */
    List<ProductDTO> getProductsByName(String name);
    
    /**
     * Retrieves all active products.
     * Active products are those available for purchase.
     *
     * @return a list of active products
     */
    List<ProductDTO> getActiveProducts();
    
    /**
     * Retrieves the top selling products based on sales volume.
     *
     * @param limit the maximum number of products to return
     * @return a list of the top selling products, limited to the specified count
     * @throws IllegalArgumentException if limit is less than or equal to zero
     */
    List<ProductDTO> getTopSellingProducts(int limit);
    
    /**
     * Retrieves newly added products.
     * Products are typically sorted by creation date in descending order.
     *
     * @param limit the maximum number of products to return
     * @return a list of new arrivals, limited to the specified count
     * @throws IllegalArgumentException if limit is less than or equal to zero
     * 
     * TODO: Define the time period for "new arrivals" (e.g., last 30 days)
     */
    List<ProductDTO> getNewArrivals(int limit);
}