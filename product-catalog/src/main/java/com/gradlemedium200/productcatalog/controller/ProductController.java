package com.gradlemedium200.productcatalog.controller;

import com.gradlemedium200.productcatalog.dto.ProductDTO;
import com.gradlemedium200.productcatalog.exception.ProductNotFoundException;
import com.gradlemedium200.productcatalog.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing product endpoints.
 * Provides APIs for product creation, retrieval, update and deletion.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    /**
     * Constructor for dependency injection.
     *
     * @param productService the product service implementation
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET endpoint to retrieve all products.
     *
     * @return ResponseEntity containing list of all products
     */
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * GET endpoint to retrieve a product by ID.
     *
     * @param id the product ID
     * @return ResponseEntity containing the product if found
     * @throws ProductNotFoundException if the product with the given ID does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
    }

    /**
     * GET endpoint to retrieve a product by SKU.
     *
     * @param sku the product SKU
     * @return ResponseEntity containing the product if found
     * @throws ProductNotFoundException if the product with the given SKU does not exist
     */
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductDTO> getProductBySku(@PathVariable String sku) {
        return productService.getProductBySku(sku)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with SKU: " + sku));
    }

    /**
     * POST endpoint to create a new product.
     *
     * @param productDTO the product data to create
     * @return ResponseEntity containing the created product with status code 201 (CREATED)
     * @throws IllegalArgumentException if the product data is invalid
     */
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        if (!productDTO.isValid()) {
            // Additional validation beyond what @Valid provides
            return ResponseEntity.badRequest().build();
        }
        
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    /**
     * PUT endpoint to update an existing product.
     *
     * @param id the ID of the product to update
     * @param productDTO the updated product data
     * @return ResponseEntity containing the updated product
     * @throws ProductNotFoundException if the product with the given ID does not exist
     * @throws IllegalArgumentException if the product data is invalid
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        
        // Validate if the product exists first to provide clear error message
        productService.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        
        // Additional validation
        if (!productDTO.isValid()) {
            return ResponseEntity.badRequest().build();
        }
        
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * DELETE endpoint to delete a product.
     *
     * @param id the ID of the product to delete
     * @return ResponseEntity with status code 204 (NO_CONTENT)
     * @throws ProductNotFoundException if the product with the given ID does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        // Check if product exists first
        productService.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET endpoint to retrieve products by category.
     *
     * @param categoryId the category ID to filter by
     * @return ResponseEntity containing list of products in the specified category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductDTO> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(products);
    }

    /**
     * GET endpoint to retrieve products by name.
     * The search is typically case-insensitive and may include partial matches.
     *
     * @param name the product name to search for
     * @return ResponseEntity containing list of products matching the search criteria
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> getProductsByName(@RequestParam String name) {
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        List<ProductDTO> products = productService.getProductsByName(name);
        return ResponseEntity.ok(products);
    }

    /**
     * GET endpoint to retrieve all active products.
     * Active products are those available for purchase.
     *
     * @return ResponseEntity containing list of active products
     */
    @GetMapping("/active")
    public ResponseEntity<List<ProductDTO>> getActiveProducts() {
        List<ProductDTO> products = productService.getActiveProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * GET endpoint to retrieve top selling products.
     *
     * @param limit the maximum number of products to return (default: 10)
     * @return ResponseEntity containing list of the top selling products
     * @throws IllegalArgumentException if limit is less than or equal to zero
     */
    @GetMapping("/top-selling")
    public ResponseEntity<List<ProductDTO>> getTopSellingProducts(
            @RequestParam(defaultValue = "10") int limit) {
        
        if (limit <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            List<ProductDTO> products = productService.getTopSellingProducts(limit);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * GET endpoint to retrieve newly added products.
     *
     * @param limit the maximum number of products to return (default: 10)
     * @return ResponseEntity containing list of new arrivals
     * @throws IllegalArgumentException if limit is less than or equal to zero
     * 
     * TODO: Add filtering options for time period of new arrivals
     * FIXME: Consider pagination for large result sets
     */
    @GetMapping("/new-arrivals")
    public ResponseEntity<List<ProductDTO>> getNewArrivals(
            @RequestParam(defaultValue = "10") int limit) {
        
        if (limit <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            List<ProductDTO> products = productService.getNewArrivals(limit);
            return ResponseEntity.ok(products);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}