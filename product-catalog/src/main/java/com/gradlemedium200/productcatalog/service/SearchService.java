package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.SearchRequestDTO;
import com.gradlemedium200.productcatalog.dto.SearchResultDTO;

import java.util.List;

/**
 * Service interface for product search functionality.
 * This interface defines methods for searching products in the catalog
 * based on various criteria and provides autocomplete suggestions.
 */
public interface SearchService {
    
    /**
     * Searches for products based on the provided criteria.
     * This is the primary search method that accepts a complex search request
     * with multiple filtering options, sorting, and pagination.
     *
     * @param searchRequest the detailed search request containing all search criteria
     * @return a SearchResultDTO containing matched products and metadata
     * @throws IllegalArgumentException if the search request is invalid
     */
    SearchResultDTO search(SearchRequestDTO searchRequest);
    
    /**
     * Searches for products by a simple text query.
     * This is a convenience method for basic text-based searches with pagination.
     *
     * @param query the text query to search for
     * @param page the page number (0-based)
     * @param size the number of results per page
     * @return a SearchResultDTO containing matched products and metadata
     * @throws IllegalArgumentException if pagination parameters are invalid
     */
    SearchResultDTO searchByQuery(String query, int page, int size);
    
    /**
     * Searches for products within a specific category.
     * This is a convenience method for category-based searches with pagination.
     *
     * @param categoryId the ID of the category to search within
     * @param page the page number (0-based)
     * @param size the number of results per page
     * @return a SearchResultDTO containing matched products and metadata
     * @throws IllegalArgumentException if pagination parameters are invalid
     */
    SearchResultDTO searchByCategory(Long categoryId, int page, int size);
    
    /**
     * Gets autocomplete suggestions for a search query.
     * This method provides real-time suggestions as users type search queries.
     *
     * @param query the partial search query
     * @param limit the maximum number of suggestions to return
     * @return a list of suggested search terms
     * @throws IllegalArgumentException if limit is negative
     */
    List<String> getAutocompleteSuggestions(String query, int limit);
    
    // TODO: Add methods for faceted search
    
    // TODO: Add method for advanced filtering with custom specifications
    
    // FIXME: Current implementation doesn't handle special characters in search properly
}