package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.ProductReviewDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing product review operations.
 * This interface provides methods to handle CRUD operations for product reviews,
 * as well as specialized operations like approval, rejection, and helpfulness marking.
 */
public interface ProductReviewService {
    
    /**
     * Retrieves all product reviews in the system.
     * 
     * @return a list of all product reviews
     */
    List<ProductReviewDTO> getAllReviews();
    
    /**
     * Retrieves a specific product review by its ID.
     * 
     * @param id the ID of the review to retrieve
     * @return an Optional containing the review if found, or empty if not found
     */
    Optional<ProductReviewDTO> getReviewById(Long id);
    
    /**
     * Retrieves all reviews for a specific product.
     * 
     * @param productId the ID of the product to get reviews for
     * @return a list of reviews for the specified product
     */
    List<ProductReviewDTO> getReviewsByProduct(Long productId);
    
    /**
     * Retrieves only the approved reviews for a specific product.
     * This method is typically used for public-facing displays.
     * 
     * @param productId the ID of the product to get approved reviews for
     * @return a list of approved reviews for the specified product
     */
    List<ProductReviewDTO> getApprovedReviewsByProduct(Long productId);
    
    /**
     * Retrieves all reviews written by a specific user.
     * 
     * @param userId the ID of the user who wrote the reviews
     * @return a list of reviews written by the specified user
     */
    List<ProductReviewDTO> getReviewsByUser(Long userId);
    
    /**
     * Creates a new product review.
     * 
     * @param reviewDTO the product review data to create
     * @return the created review with generated ID and metadata
     */
    ProductReviewDTO createReview(ProductReviewDTO reviewDTO);
    
    /**
     * Updates an existing product review.
     * 
     * @param id the ID of the review to update
     * @param reviewDTO the updated review data
     * @return the updated review data
     * @throws com.gradlemedium200.productcatalog.exception.ProductNotFoundException if the review does not exist
     */
    ProductReviewDTO updateReview(Long id, ProductReviewDTO reviewDTO);
    
    /**
     * Deletes a product review.
     * 
     * @param id the ID of the review to delete
     * @throws com.gradlemedium200.productcatalog.exception.ProductNotFoundException if the review does not exist
     */
    void deleteReview(Long id);
    
    /**
     * Approves a product review, making it visible in public listings.
     * 
     * @param id the ID of the review to approve
     * @return the updated review with approved status
     * @throws com.gradlemedium200.productcatalog.exception.ProductNotFoundException if the review does not exist
     */
    ProductReviewDTO approveReview(Long id);
    
    /**
     * Rejects a product review, preventing it from appearing in public listings.
     * 
     * @param id the ID of the review to reject
     * @return the updated review with rejected status
     * @throws com.gradlemedium200.productcatalog.exception.ProductNotFoundException if the review does not exist
     */
    ProductReviewDTO rejectReview(Long id);
    
    /**
     * Gets all reviews that are waiting for approval.
     * 
     * @return a list of reviews pending approval
     */
    List<ProductReviewDTO> getPendingReviews();
    
    /**
     * Marks a review as helpful by incrementing its helpful votes count.
     * 
     * @param id the ID of the review to mark as helpful
     * @return the updated review with incremented helpful votes
     * @throws com.gradlemedium200.productcatalog.exception.ProductNotFoundException if the review does not exist
     */
    ProductReviewDTO markReviewAsHelpful(Long id);
    
    // TODO: Add method for marking reviews as not helpful
    
    // TODO: Add method for filtering reviews by rating range
    
    // TODO: Consider adding pagination support for review listing methods
    
    // FIXME: Consider adding security checks to ensure users can only modify their own reviews
}