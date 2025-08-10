package com.gradlemedium200.productcatalog.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * Data Transfer Object for product search requests.
 * This class encapsulates all parameters needed for searching and filtering products
 * in the product catalog system.
 */
@Data
public class SearchRequestDTO {
    
    /**
     * Search query string used for text-based searches
     */
    private String query;
    
    /**
     * ID of category to filter products by
     */
    private Long categoryId;
    
    /**
     * Minimum price filter for product search results
     */
    private BigDecimal minPrice;
    
    /**
     * Maximum price filter for product search results
     */
    private BigDecimal maxPrice;
    
    /**
     * Minimum rating filter for product search results
     */
    private Double minRating;
    
    /**
     * Flag to filter for in-stock products only
     */
    private Boolean inStockOnly = false;
    
    /**
     * Page number for pagination (0-based)
     */
    private int page;
    
    /**
     * Page size for pagination
     */
    private int size;
    
    /**
     * Field to sort results by (e.g., "price", "name", "rating")
     */
    private String sortBy;
    
    /**
     * Sort direction ("asc" or "desc")
     */
    private String sortDirection;
    
    /**
     * List of tags to filter products by
     */
    private List<String> tags;
    
    /**
     * Validates if the search request parameters are within acceptable ranges.
     * 
     * @return true if the request parameters are valid, false otherwise
     */
    public boolean isValid() {
        // Validate pagination parameters
        if (page < 0 || size <= 0 || size > 100) {
            return false;
        }
        
        // Validate price range if both are provided
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            return false;
        }
        
        // Validate rating range
        if (minRating != null && (minRating < 0 || minRating > 5)) {
            return false;
        }
        
        // Validate sort direction if provided
        if (sortDirection != null && 
            !sortDirection.equalsIgnoreCase("asc") && 
            !sortDirection.equalsIgnoreCase("desc")) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Get whether to filter for in-stock products only
     *
     * @return true if filtering for in-stock products only, false otherwise
     */
    public Boolean getInStockOnly() {
        return inStockOnly != null ? inStockOnly : false;
    }
    
    /**
     * Set whether to filter for in-stock products only
     *
     * @param inStockOnly true to filter for in-stock products only, false otherwise
     */
    public void setInStockOnly(Boolean inStockOnly) {
        this.inStockOnly = inStockOnly;
    }
    
    /**
     * Creates a builder for constructing SearchRequestDTO with a fluent API
     * 
     * @return a new SearchRequestDTOBuilder instance
     */
    public static SearchRequestDTOBuilder builder() {
        return new SearchRequestDTOBuilder();
    }
    
    /**
     * Builder class for SearchRequestDTO
     * Provides a fluent API for constructing search request objects
     */
    public static class SearchRequestDTOBuilder {
        private final SearchRequestDTO dto;
        
        public SearchRequestDTOBuilder() {
            this.dto = new SearchRequestDTO();
            
            // Set default values
            this.dto.page = 0;
            this.dto.size = 20;
            this.dto.sortDirection = "asc";
            this.dto.inStockOnly = false;
        }
        
        public SearchRequestDTOBuilder query(String query) {
            this.dto.query = query;
            return this;
        }
        
        public SearchRequestDTOBuilder categoryId(Long categoryId) {
            this.dto.categoryId = categoryId;
            return this;
        }
        
        public SearchRequestDTOBuilder priceRange(BigDecimal min, BigDecimal max) {
            this.dto.minPrice = min;
            this.dto.maxPrice = max;
            return this;
        }
        
        public SearchRequestDTOBuilder minRating(Double minRating) {
            this.dto.minRating = minRating;
            return this;
        }
        
        public SearchRequestDTOBuilder inStockOnly(boolean inStockOnly) {
            this.dto.inStockOnly = inStockOnly;
            return this;
        }
        
        public SearchRequestDTOBuilder pagination(int page, int size) {
            this.dto.page = page;
            this.dto.size = size;
            return this;
        }
        
        public SearchRequestDTOBuilder sorting(String sortBy, String sortDirection) {
            this.dto.sortBy = sortBy;
            this.dto.sortDirection = sortDirection;
            return this;
        }
        
        public SearchRequestDTOBuilder tags(List<String> tags) {
            this.dto.tags = tags;
            return this;
        }
        
        public SearchRequestDTO build() {
            // TODO: Add validation before returning the built object
            return this.dto;
        }
    }
}