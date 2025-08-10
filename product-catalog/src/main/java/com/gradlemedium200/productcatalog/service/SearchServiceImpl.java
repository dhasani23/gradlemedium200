package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.ProductDTO;
import com.gradlemedium200.productcatalog.dto.SearchRequestDTO;
import com.gradlemedium200.productcatalog.dto.SearchResultDTO;
import com.gradlemedium200.productcatalog.mapper.ProductMapper;
import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.productcatalog.repository.ProductRepository;
import com.gradlemedium200.productcatalog.specification.ProductSearchSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the SearchService interface.
 * This class handles product search functionality, including filtering, sorting, 
 * and pagination of search results.
 */
@Service
public class SearchServiceImpl implements SearchService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductSearchSpecification productSearchSpecification;

    /**
     * Constructor for SearchServiceImpl.
     *
     * @param productRepository Repository for product data access
     * @param productMapper Mapper for converting between Product entities and DTOs
     * @param productSearchSpecification Specification builder for product search queries
     */
    @Autowired
    public SearchServiceImpl(ProductRepository productRepository, 
                            ProductMapper productMapper, 
                            ProductSearchSpecification productSearchSpecification) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productSearchSpecification = productSearchSpecification;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SearchResultDTO search(SearchRequestDTO searchRequest) {
        if (searchRequest == null) {
            throw new IllegalArgumentException("Search request cannot be null");
        }

        // Validate pagination parameters
        if (!searchRequest.isValid()) {
            throw new IllegalArgumentException("Invalid search request parameters");
        }

        // Build the specification based on search criteria
        Specification<Product> spec = productSearchSpecification.buildSpecification(searchRequest);

        // Determine sort direction
        Sort.Direction direction = "desc".equalsIgnoreCase(searchRequest.getSortDirection()) 
            ? Sort.Direction.DESC 
            : Sort.Direction.ASC;

        // Create sort object based on provided sort field or default to "id"
        String sortBy = searchRequest.getSortBy() != null ? searchRequest.getSortBy() : "id";
        Sort sort = Sort.by(direction, sortBy);

        // Create pageable object
        PageRequest pageable = PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);

        // Execute search with specification and pagination
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        // Convert product entities to DTOs
        List<ProductDTO> productDTOs = productPage.getContent().stream()
            .map(productMapper::toDTO)
            .collect(Collectors.toList());

        // Create and return search result DTO
        SearchResultDTO result = new SearchResultDTO();
        result.setProducts(productDTOs);
        result.setTotalItems(productPage.getTotalElements());
        result.setTotalPages(productPage.getTotalPages());
        result.setCurrentPage(productPage.getNumber());
        result.setPageSize(productPage.getSize());
        result.setQuery(searchRequest.getQuery());
        result.setCategoryId(searchRequest.getCategoryId());
        
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SearchResultDTO searchByQuery(String query, int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Invalid pagination parameters");
        }

        // Create a search request for the simple query
        SearchRequestDTO searchRequest = new SearchRequestDTO();
        searchRequest.setQuery(query);
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        
        // Delegate to the main search method
        return search(searchRequest);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SearchResultDTO searchByCategory(Long categoryId, int page, int size) {
        if (categoryId == null || categoryId <= 0 || page < 0 || size <= 0) {
            throw new IllegalArgumentException("Invalid search parameters");
        }

        // Create a search request for the category search
        SearchRequestDTO searchRequest = new SearchRequestDTO();
        searchRequest.setCategoryId(categoryId);
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        
        // Delegate to the main search method
        return search(searchRequest);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> getAutocompleteSuggestions(String query, int limit) {
        if (query == null || query.trim().isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }

        // Find products with names containing the query
        List<Product> matchingProducts = productRepository.findByNameContainingIgnoreCase(query.trim());
        
        // Extract product names and limit the results
        return matchingProducts.stream()
            .map(Product::getName)
            .distinct()
            .limit(limit)
            .collect(Collectors.toList());
    }
}