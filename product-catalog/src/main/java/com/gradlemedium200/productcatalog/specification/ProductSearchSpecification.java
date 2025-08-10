package com.gradlemedium200.productcatalog.specification;

import org.springframework.data.jpa.domain.Specification;
import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.productcatalog.dto.SearchRequestDTO;
import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Specification class for dynamic product searching using Spring Data JPA.
 * This class provides methods to create JPA specifications for filtering products
 * based on various criteria.
 */
@Component
public class ProductSearchSpecification {
    
    /**
     * Builds a complete specification from the search request DTO.
     * Combines multiple criteria based on the provided search parameters.
     * 
     * @param searchRequest The search request containing filter criteria
     * @return A specification for filtering products
     */
    @SuppressWarnings("unchecked")
    public Specification<Product> buildSpecification(SearchRequestDTO searchRequest) {
        // Using raw type for compatibility
        Specification specification = Specification.where(null);
        
        // Add name criteria
        if (searchRequest.getQuery() != null && !searchRequest.getQuery().trim().isEmpty()) {
            specification = specification.and(hasName(searchRequest.getQuery()));
        }
        
        // Add category criteria
        if (searchRequest.getCategoryId() != null) {
            specification = specification.and(hasCategory(searchRequest.getCategoryId()));
        }
        
        // Add price range criteria
        if (searchRequest.getMinPrice() != null || searchRequest.getMaxPrice() != null) {
            specification = specification.and(hasPriceBetween(
                searchRequest.getMinPrice(), searchRequest.getMaxPrice()));
        }
        
        // Add in-stock criteria
        if (searchRequest.getInStockOnly() != null && searchRequest.getInStockOnly()) {
            specification = specification.and(isActive(true));
        }
        
        // Add text search in multiple fields
        if (searchRequest.getQuery() != null && !searchRequest.getQuery().trim().isEmpty()) {
            specification = specification.and(containsTextInFields(
                searchRequest.getQuery(), 
                new String[]{"name", "description", "sku"}));
        }
        
        return (Specification<Product>) specification;
    }
    
    /**
     * Creates a specification for filtering products by name.
     * Performs a case-insensitive search for partial matches.
     * 
     * @param name The product name to search for
     * @return A specification for name filtering
     */
    public Specification<Product> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")),
                "%" + name.toLowerCase() + "%"
            );
        };
    }
    
    /**
     * Creates a specification for filtering products by category ID.
     * 
     * @param categoryId The category ID to filter by
     * @return A specification for category filtering
     */
    public Specification<Product> hasCategory(Long categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("category").get("id"), categoryId);
        };
    }
    
    /**
     * Creates a specification for filtering products by price range.
     * Products will be included if their base price is between minPrice and maxPrice.
     * If either minPrice or maxPrice is null, that boundary is not applied.
     * 
     * @param minPrice The minimum price (inclusive)
     * @param maxPrice The maximum price (inclusive)
     * @return A specification for price range filtering
     */
    public Specification<Product> hasPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            // If both price limits are null, no filtering is applied
            if (minPrice == null && maxPrice == null) {
                return criteriaBuilder.conjunction();
            }
            
            // Apply min price if it exists
            if (minPrice != null && maxPrice == null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("basePrice"), minPrice);
            }
            
            // Apply max price if it exists
            if (minPrice == null && maxPrice != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("basePrice"), maxPrice);
            }
            
            // Apply both price limits
            return criteriaBuilder.between(root.get("basePrice"), minPrice, maxPrice);
        };
    }
    
    /**
     * Creates a specification for filtering active or inactive products.
     * 
     * @param active Whether to filter for active (true) or inactive (false) products
     * @return A specification for active status filtering
     */
    public Specification<Product> isActive(boolean active) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("active"), active);
    }
    
    /**
     * Creates a specification for filtering products by text in multiple fields.
     * Performs a case-insensitive search for partial matches in any of the specified fields.
     * 
     * @param text The text to search for
     * @param fields The fields to search in
     * @return A specification for text search across multiple fields
     */
    public Specification<Product> containsTextInFields(String text, String[] fields) {
        return (root, query, criteriaBuilder) -> {
            if (text == null || text.trim().isEmpty() || fields == null || fields.length == 0) {
                return criteriaBuilder.conjunction();
            }
            
            List<Predicate> predicates = new ArrayList<>();
            String searchTerm = "%" + text.toLowerCase() + "%";
            
            for (String field : fields) {
                if (StringUtils.hasText(field)) {
                    predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get(field)),
                        searchTerm
                    ));
                }
            }
            
            // If we have multiple fields, connect them with OR
            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }
    
    /**
     * Returns empty list in a Java 8 compatible way.
     * 
     * @param <T> type of list elements
     * @return empty list
     */
    public <T> List<T> emptyList() {
        return Collections.emptyList();
    }
}