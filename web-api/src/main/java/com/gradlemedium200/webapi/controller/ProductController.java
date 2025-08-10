package com.gradlemedium200.webapi.controller;

import com.gradlemedium200.productcatalog.service.ProductService;
import com.gradlemedium200.webapi.model.ApiResponse;
import com.gradlemedium200.webapi.model.request.ProductRequest;
import com.gradlemedium200.webapi.util.MapUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * REST controller for product-related endpoints, handling product listings, details, 
 * and search functionality.
 * 
 * This controller provides endpoints for retrieving product information, searching products, 
 * and performing CRUD operations on products. It serves as the API layer between client 
 * applications and the product catalog services.
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController implements ApiController {

    private static final Logger LOGGER = Logger.getLogger(ProductController.class.getName());
    private static final String API_VERSION = "v1";
    private static final String BASE_PATH = "/api/v1/products";
    
    private final ProductService productService;

    /**
     * Constructor with product service.
     * 
     * @param productService Service for product operations
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get the API version supported by this controller.
     * 
     * @return The API version string
     */
    @Override
    public String getApiVersion() {
        return API_VERSION;
    }

    /**
     * Get the base request path for this controller.
     * 
     * @return The base path string
     */
    @Override
    public String getBasePath() {
        return BASE_PATH;
    }

    /**
     * Get paginated list of products.
     * 
     * @param page Page number (zero-based)
     * @param size Number of items per page
     * @return Response with paginated list of products
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllProducts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        try {
            LOGGER.info("Fetching products page " + page + " with size " + size);
            
            // Create response with pagination information
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("products", productService.getAllProducts());
            responseMap.put("currentPage", page);
            responseMap.put("pageSize", size);
            
            // TODO: Add total count and pages information from actual paginated result
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Products retrieved successfully", responseMap));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving products: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while retrieving products"));
        }
    }

    /**
     * Get product details by ID.
     * 
     * @param productId The product ID
     * @return Response with product details
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse> getProductById(@PathVariable Long productId) {
        try {
            LOGGER.info("Fetching product with ID: " + productId);
            
            // Get product by ID using the DTO-returning method, not the Object-returning one
            return productService.getProductById(productId)
                    .map(product -> ResponseEntity.ok(ApiResponse.success(
                            "Product retrieved successfully", product)))
                    .orElseGet(() -> ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body(ApiResponse.error("Product not found with ID: " + productId)));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while retrieving the product"));
        }
    }

    /**
     * Search products by query string.
     * 
     * @param query The search query
     * @param page Page number (zero-based)
     * @param size Number of items per page
     * @return Response with search results
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchProducts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        try {
            LOGGER.info("Searching products with query: " + query + ", page: " + page + ", size: " + size);
            
            // Perform product search
            Map<String, Object> searchResults = new HashMap<>();
            searchResults.put("products", productService.getProductsByName(query));
            searchResults.put("query", query);
            searchResults.put("currentPage", page);
            searchResults.put("pageSize", size);
            
            // TODO: Implement proper search with pagination through ProductService
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Search completed successfully", searchResults));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error searching products: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while searching products"));
        }
    }

    /**
     * Get products by category.
     * 
     * @param categoryId The category ID
     * @param page Page number (zero-based)
     * @param size Number of items per page
     * @return Response with products in the category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        try {
            LOGGER.info("Fetching products for category ID: " + categoryId + 
                    ", page: " + page + ", size: " + size);
            
            // Create response with products in category
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("products", productService.getProductsByCategory(categoryId));
            responseMap.put("categoryId", categoryId);
            responseMap.put("currentPage", page);
            responseMap.put("pageSize", size);
            
            // TODO: Add category name and other metadata
            // TODO: Implement proper pagination through ProductService
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Products retrieved successfully", responseMap));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving products by category: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while retrieving products by category"));
        }
    }

    /**
     * Create new product.
     * 
     * @param productRequest Product creation request
     * @return Response with created product
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        try {
            LOGGER.info("Creating new product with name: " + productRequest.getName());
            
            // Check if SKU is already in use
            // FIXME: Implement SKU uniqueness check
            
            // Convert request to DTO and create product using the Object-accepting method
            Object createdProduct = productService.createProduct(convertToProductDTO(productRequest));
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Product created successfully", createdProduct));
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid product data: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception creating product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You don't have permission to create products"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while creating the product"));
        }
    }

    /**
     * Update existing product.
     * 
     * @param productId The product ID
     * @param productRequest Updated product data
     * @return Response with updated product
     */
    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequest productRequest) {
        try {
            LOGGER.info("Updating product with ID: " + productId);
            
            // Check if product exists using the DTO-returning method
            if (!productService.getProductById(productId).isPresent()) {
                LOGGER.warning("Product not found with ID: " + productId);
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Product not found with ID: " + productId));
            }
            
            // Convert request to DTO and update product
            Object updatedProduct = productService.updateProduct(productId, convertToProductDTO(productRequest));
            return ResponseEntity.ok(ApiResponse.success(
                    "Product updated successfully", updatedProduct));
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid product data: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception updating product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You don't have permission to update this product"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while updating the product"));
        }
    }

    /**
     * Delete product.
     * 
     * @param productId The product ID
     * @return Response with deletion result
     */
    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long productId) {
        try {
            LOGGER.info("Deleting product with ID: " + productId);
            
            // Check if product exists
            if (!productService.getProductById(productId).isPresent()) {
                LOGGER.warning("Product not found with ID: " + productId);
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Product not found with ID: " + productId));
            }
            
            // Delete the product
            productService.deleteProduct(productId);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Product deleted successfully", null));
        } catch (SecurityException e) {
            LOGGER.log(Level.WARNING, "Security exception deleting product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("You don't have permission to delete this product"));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting product: " + e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while deleting the product"));
        }
    }
    
    /**
     * Converts ProductRequest to ProductDTO.
     * 
     * @param request The ProductRequest to convert
     * @return The converted ProductDTO
     */
    private Object convertToProductDTO(ProductRequest request) {
        // TODO: Replace this with a proper mapping implementation
        // This is a placeholder method that needs to be implemented
        // with actual mapping between ProductRequest and ProductDTO
        
        Map<String, Object> dto = new HashMap<>();
        dto.put("name", request.getName());
        dto.put("description", request.getDescription());
        dto.put("sku", request.getSku());
        dto.put("basePrice", request.getBasePrice());
        dto.put("imageUrl", request.getImageUrl());
        dto.put("weight", request.getWeight());
        dto.put("dimensions", request.getDimensions());
        dto.put("categoryId", request.getCategoryId());
        dto.put("active", request.isActive());
        
        return dto;
    }
}