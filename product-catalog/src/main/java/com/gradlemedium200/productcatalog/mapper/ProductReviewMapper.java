package com.gradlemedium200.productcatalog.mapper;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

import com.gradlemedium200.productcatalog.model.ProductReview;
import com.gradlemedium200.productcatalog.dto.ProductReviewDTO;
import com.gradlemedium200.productcatalog.repository.ProductRepository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for converting between ProductReview entities and DTOs.
 * This class handles the conversion between the data layer (entities) and the presentation layer (DTOs).
 */
@Component
public class ProductReviewMapper {

    private final ProductRepository productRepository;

    /**
     * Constructor for dependency injection.
     *
     * @param productRepository Repository for Product entities
     */
    @Autowired
    public ProductReviewMapper(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Converts a ProductReview entity to a ProductReviewDTO.
     *
     * @param productReview The ProductReview entity to convert
     * @return The corresponding ProductReviewDTO
     */
    public ProductReviewDTO toDTO(ProductReview productReview) {
        if (productReview == null) {
            return null;
        }

        ProductReviewDTO dto = new ProductReviewDTO();
        dto.setId(productReview.getId());
        dto.setRating(productReview.getRating());
        dto.setComment(productReview.getComment());
        dto.setReviewDate(productReview.getReviewDate());
        dto.setHelpfulVotes(productReview.getHelpfulVotes());
        
        // Set product ID if the product is not null
        if (productReview.getProduct() != null) {
            dto.setProductId(productReview.getProduct().getId());
            dto.setProductName(productReview.getProduct().getName());
        }
        
        // Set user information if available
        if (productReview.getUserId() != null) {
            dto.setUserId(productReview.getUserId());
            dto.setUsername(productReview.getUsername());
        }
        
        // FIXME: Add validation for rating range
        
        return dto;
    }

    /**
     * Converts a list of ProductReview entities to a list of ProductReviewDTOs.
     *
     * @param productReviews The list of ProductReview entities to convert
     * @return The list of corresponding ProductReviewDTOs
     */
    public List<ProductReviewDTO> toDTOList(List<ProductReview> productReviews) {
        if (productReviews == null) {
            return Collections.emptyList();
        }
        
        return productReviews.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts a ProductReviewDTO to a ProductReview entity.
     *
     * @param productReviewDTO The ProductReviewDTO to convert
     * @return The corresponding ProductReview entity
     */
    public ProductReview toEntity(ProductReviewDTO productReviewDTO) {
        if (productReviewDTO == null) {
            return null;
        }

        ProductReview entity = new ProductReview();
        
        // Set the basic properties
        entity.setId(productReviewDTO.getId());
        entity.setRating(productReviewDTO.getRating());
        entity.setComment(productReviewDTO.getComment());
        entity.setReviewDate(productReviewDTO.getReviewDate());
        entity.setHelpfulVotes(productReviewDTO.getHelpfulVotes());
        
        // Set the user information
        entity.setUserId(productReviewDTO.getUserId());
        entity.setUsername(productReviewDTO.getUsername());
        
        // TODO: Consider adding validation for required fields
        
        // Set the product relationship if a productId is provided
        if (productReviewDTO.getProductId() != null) {
            entity.setProduct(
                productRepository.findById(productReviewDTO.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found with ID: " + productReviewDTO.getProductId()
                    ))
            );
        }
        
        return entity;
    }

    /**
     * Updates a ProductReview entity with values from a ProductReviewDTO.
     *
     * @param productReviewDTO The source ProductReviewDTO
     * @param productReview The target ProductReview entity to update
     */
    public void updateEntityFromDTO(ProductReviewDTO productReviewDTO, ProductReview productReview) {
        if (productReviewDTO == null || productReview == null) {
            return;
        }
        
        // Update basic properties
        productReview.setRating(productReviewDTO.getRating());
        productReview.setComment(productReviewDTO.getComment());
        productReview.setHelpfulVotes(productReviewDTO.getHelpfulVotes());
        
        // Only update review date if it's changed
        if (productReviewDTO.getReviewDate() != null &&
                (productReview.getReviewDate() == null ||
                !productReview.getReviewDate().equals(productReviewDTO.getReviewDate()))) {
            productReview.setReviewDate(productReviewDTO.getReviewDate());
        }
        
        // Update user information if provided
        if (productReviewDTO.getUserId() != null) {
            productReview.setUserId(productReviewDTO.getUserId());
        }
        
        if (productReviewDTO.getUsername() != null) {
            productReview.setUsername(productReviewDTO.getUsername());
        }
        
        // Update product relationship if product ID changed
        if (productReviewDTO.getProductId() != null && 
                (productReview.getProduct() == null || 
                 !productReview.getProduct().getId().equals(productReviewDTO.getProductId()))) {
            
            productReview.setProduct(
                productRepository.findById(productReviewDTO.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found with ID: " + productReviewDTO.getProductId()
                    ))
            );
        }
        
        // FIXME: Consider adding validation for rating range (1-5)
    }
}