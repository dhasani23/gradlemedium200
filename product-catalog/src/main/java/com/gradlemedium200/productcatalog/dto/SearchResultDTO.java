package com.gradlemedium200.productcatalog.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collections;

/**
 * Data Transfer Object for product search results.
 * This class encapsulates all data related to a product search operation,
 * including the results, pagination information, and search metadata.
 */
@Data
public class SearchResultDTO {
    
    /**
     * List of products matching the search criteria
     */
    private List<ProductDTO> products;
    
    /**
     * Total number of items matching the search criteria
     */
    private long totalItems;
    
    /**
     * Total number of pages
     */
    private int totalPages;
    
    /**
     * Current page number
     */
    private int currentPage;
    
    /**
     * Page size (number of items per page)
     */
    private int pageSize;
    
    /**
     * Category ID used for filtering
     */
    private Long categoryId;
    
    /**
     * Available facets for further filtering
     * Key: facet name, Value: list of available facet values
     */
    private Map<String, List<String>> facets;
    
    /**
     * Categories matching the search criteria
     */
    private List<CategoryDTO> categories;
    
    /**
     * The search query that was executed
     */
    private String query;
    
    /**
     * Search execution time in milliseconds
     */
    private long executionTimeMs;
    
    /**
     * Default constructor initializing the collections
     */
    public SearchResultDTO() {
        products = new ArrayList<>();
        facets = new HashMap<>();
        categories = new ArrayList<>();
        currentPage = 1;
        pageSize = 10;
    }
    
    /**
     * Constructor with essential search result information
     * 
     * @param query The search query that was executed
     * @param products List of products matching the search criteria
     * @param totalItems Total number of items matching the search criteria
     * @param currentPage Current page number
     * @param totalPages Total number of pages
     */
    public SearchResultDTO(String query, List<ProductDTO> products, long totalItems, 
                          int currentPage, int totalPages) {
        this.query = query;
        this.products = products != null ? products : new ArrayList<>();
        this.totalItems = totalItems;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        this.facets = new HashMap<>();
        this.categories = new ArrayList<>();
        this.pageSize = products != null ? products.size() : 0;
    }
    
    /**
     * Adds a facet to the search results
     * 
     * @param facetName The name of the facet
     * @param facetValues List of values for this facet
     */
    public void addFacet(String facetName, List<String> facetValues) {
        if (facetName != null && facetValues != null) {
            facets.put(facetName, facetValues);
        }
    }
    
    /**
     * Adds a value to an existing facet or creates a new facet
     * 
     * @param facetName The name of the facet
     * @param facetValue The value to add to the facet
     */
    public void addFacetValue(String facetName, String facetValue) {
        if (facetName == null || facetValue == null) {
            return;
        }
        
        List<String> values = facets.getOrDefault(facetName, new ArrayList<>());
        values.add(facetValue);
        facets.put(facetName, values);
    }
    
    /**
     * Checks if the search returned any results
     * 
     * @return true if the search returned at least one product, false otherwise
     */
    public boolean hasResults() {
        return products != null && !products.isEmpty();
    }
    
    /**
     * Gets the number of products in the current page
     * 
     * @return The number of products in the current page
     */
    public int getPageSize() {
        return pageSize > 0 ? pageSize : (products != null ? products.size() : 0);
    }
    
    /**
     * Sets the page size
     * 
     * @param pageSize The page size to set
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
    
    /**
     * Gets the category ID
     * 
     * @return The category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }
    
    /**
     * Sets the category ID
     * 
     * @param categoryId The category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
    
    /**
     * Checks if there is a next page available
     * 
     * @return true if there is a next page, false otherwise
     */
    public boolean hasNextPage() {
        return currentPage < totalPages;
    }
    
    /**
     * Checks if there is a previous page available
     * 
     * @return true if there is a previous page, false otherwise
     */
    public boolean hasPreviousPage() {
        return currentPage > 1;
    }
    
    /**
     * Returns the next page number if available
     * 
     * @return The next page number or -1 if there is no next page
     */
    public int getNextPageNumber() {
        return hasNextPage() ? currentPage + 1 : -1;
    }
    
    /**
     * Returns the previous page number if available
     * 
     * @return The previous page number or -1 if there is no previous page
     */
    public int getPreviousPageNumber() {
        return hasPreviousPage() ? currentPage - 1 : -1;
    }
    
    /**
     * Gets the execution time in a human-readable format
     * 
     * @return A string representing the execution time
     */
    public String getFormattedExecutionTime() {
        if (executionTimeMs < 1000) {
            return executionTimeMs + " ms";
        } else {
            double seconds = executionTimeMs / 1000.0;
            return String.format("%.2f s", seconds);
        }
    }
    
    /**
     * Creates a summary of the search results
     * 
     * @return A string summary of the search results
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Search for '").append(query).append("': ");
        summary.append(totalItems).append(" results found ");
        summary.append("(Page ").append(currentPage).append(" of ").append(totalPages).append(")");
        summary.append(" in ").append(getFormattedExecutionTime());
        
        return summary.toString();
    }
    
    /**
     * Adds page navigation information to facilitate UI rendering
     * 
     * @param pageCount How many page numbers to include in navigation
     * @return List of page numbers for navigation
     */
    public List<Integer> getPageNavigation(int pageCount) {
        List<Integer> pages = new ArrayList<>();
        // Calculate start and end page numbers to show a window of pages around the current page
        int startPage = Math.max(1, currentPage - (pageCount / 2));
        int endPage = Math.min(totalPages, startPage + pageCount - 1);
        
        // Adjust the start if we're near the end to always show pageCount pages if possible
        if (endPage - startPage + 1 < pageCount && startPage > 1) {
            startPage = Math.max(1, endPage - pageCount + 1);
        }
        
        for (int i = startPage; i <= endPage; i++) {
            pages.add(i);
        }
        
        return pages;
    }
    
    // TODO: Add methods for sorting and filtering the results if needed
    
    /**
     * Checks if there are any categories in the search results
     * 
     * @return true if there are categories, false otherwise
     */
    public boolean hasCategories() {
        return categories != null && !categories.isEmpty();
    }
    
    /**
     * Checks if there are any facets available for filtering
     * 
     * @return true if there are facets, false otherwise
     */
    public boolean hasFacets() {
        return facets != null && !facets.isEmpty();
    }
    
    /**
     * Creates an empty search result for when no results are found
     * 
     * @param query The search query that was executed
     * @return An empty SearchResultDTO with the query information
     */
    public static SearchResultDTO emptyResult(String query) {
        SearchResultDTO result = new SearchResultDTO();
        result.setQuery(query);
        result.setTotalItems(0);
        result.setTotalPages(0);
        result.setCurrentPage(1);
        result.setExecutionTimeMs(0);
        return result;
    }
    
    /**
     * Returns an empty list for Java 8 compatibility
     * 
     * @param <T> Type of the list elements
     * @return An empty list
     */
    public static <T> List<T> emptyList() {
        return Collections.emptyList();
    }
}