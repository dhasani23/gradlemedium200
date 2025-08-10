package com.gradlemedium200.productcatalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gradlemedium200.productcatalog.model.ProductReview;
import com.gradlemedium200.productcatalog.model.Product;
import java.util.List;

/**
 * Repository interface for ProductReview entities.
 * Provides methods to perform CRUD operations on ProductReview entities
 * as well as custom query methods for fetching and counting reviews based on
 * various criteria like product, user, approval status, and rating.
 */
@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    
    /**
     * Finds all reviews for a specific product.
     *
     * @param product The product for which to find reviews
     * @return A list of reviews for the specified product
     */
    List<ProductReview> findByProduct(Product product);
    
    /**
     * Finds approved or unapproved reviews for a specific product.
     *
     * @param product The product for which to find reviews
     * @param approved Boolean flag indicating whether to fetch approved (true) or unapproved (false) reviews
     * @return A list of approved or unapproved reviews for the specified product
     */
    List<ProductReview> findByProductAndApproved(Product product, boolean approved);
    
    /**
     * Finds all reviews written by a specific user.
     *
     * @param userId The ID of the user who wrote the reviews
     * @return A list of reviews written by the specified user
     */
    List<ProductReview> findByUserId(Long userId);
    
    /**
     * Counts the number of reviews for a specific product.
     *
     * @param product The product for which to count reviews
     * @return The total number of reviews for the specified product
     */
    int countByProduct(Product product);
    
    /**
     * Counts the number of approved or unapproved reviews for a specific product.
     *
     * @param product The product for which to count reviews
     * @param approved Boolean flag indicating whether to count approved (true) or unapproved (false) reviews
     * @return The number of approved or unapproved reviews for the specified product
     */
    int countByProductAndApproved(Product product, boolean approved);
    
    /**
     * Finds reviews for a specific product with a rating greater than or equal to the specified value.
     * 
     * @param product The product for which to find reviews
     * @param rating The minimum rating threshold
     * @return A list of reviews for the specified product with ratings greater than or equal to the specified value
     * 
     * TODO: Consider adding a method to sort the results by rating in descending order
     */
    List<ProductReview> findByProductAndRatingGreaterThanEqual(Product product, int rating);
    
    /**
     * Finds all approved or unapproved reviews across all products.
     *
     * @param approved Boolean flag indicating whether to fetch approved (true) or unapproved (false) reviews
     * @return A list of all approved or unapproved reviews
     * 
     * FIXME: This might return a large number of results; consider implementing pagination
     */
    List<ProductReview> findByApproved(boolean approved);
}