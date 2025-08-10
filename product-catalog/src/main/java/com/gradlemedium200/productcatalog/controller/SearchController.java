package com.gradlemedium200.productcatalog.controller;

import com.gradlemedium200.productcatalog.dto.SearchRequestDTO;
import com.gradlemedium200.productcatalog.dto.SearchResultDTO;
import com.gradlemedium200.productcatalog.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller for handling product search functionality.
 * Provides endpoints for various types of product searches including
 * advanced search, quick search, category-based search, and autocomplete suggestions.
 */
@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final SearchService searchService;

    /**
     * Constructor for SearchController.
     *
     * @param searchService service for search operations
     */
    @Autowired
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * POST endpoint for advanced product search.
     * Accepts a complex search request with multiple criteria for filtering,
     * sorting, and pagination of product search results.
     *
     * @param searchRequest the search request containing all search criteria
     * @return ResponseEntity containing search results and HTTP status
     */
    @PostMapping
    public ResponseEntity<SearchResultDTO> search(@Valid @RequestBody SearchRequestDTO searchRequest) {
        if (!searchRequest.isValid()) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            SearchResultDTO searchResult = searchService.search(searchRequest);
            return ResponseEntity.ok(searchResult);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // Log the exception here
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET endpoint for quick product search by query string.
     * Provides a simple interface for text-based product searches with pagination.
     *
     * @param query text to search for in products
     * @param page page number (0-based), defaults to 0 if not provided
     * @param size number of results per page, defaults to 20 if not provided
     * @return ResponseEntity containing search results and HTTP status
     */
    @GetMapping("/quick")
    public ResponseEntity<SearchResultDTO> quickSearch(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        
        // Validate input parameters
        if (page < 0 || size <= 0 || size > 100) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            SearchResultDTO searchResult = searchService.searchByQuery(query, page, size);
            return ResponseEntity.ok(searchResult);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // Log the exception here
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET endpoint for searching products by category.
     * Provides a way to browse products within a specific category with pagination.
     *
     * @param categoryId ID of the category to search within
     * @param page page number (0-based), defaults to 0 if not provided
     * @param size number of results per page, defaults to 20 if not provided
     * @return ResponseEntity containing search results and HTTP status
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<SearchResultDTO> searchByCategory(
            @PathVariable Long categoryId,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        
        // Validate input parameters
        if (categoryId == null || categoryId <= 0 || page < 0 || size <= 0 || size > 100) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            SearchResultDTO searchResult = searchService.searchByCategory(categoryId, page, size);
            return ResponseEntity.ok(searchResult);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // Log the exception here
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET endpoint for search autocomplete suggestions.
     * Provides real-time suggestions as users type in the search box.
     *
     * @param query partial search query
     * @param limit maximum number of suggestions to return, defaults to 10 if not provided
     * @return ResponseEntity containing a list of suggestion strings and HTTP status
     */
    @GetMapping("/autocomplete")
    public ResponseEntity<List<String>> getAutocompleteSuggestions(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        // Validate input parameters
        if (query == null || query.trim().isEmpty() || limit <= 0 || limit > 50) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            List<String> suggestions = searchService.getAutocompleteSuggestions(query, limit);
            return ResponseEntity.ok(suggestions);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // Log the exception here
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint for faceted search functionality
    
    // TODO: Add support for search result highlighting
    
    // FIXME: Need to add proper error handling with specific error messages
    // FIXME: Consider adding caching for frequent searches
}