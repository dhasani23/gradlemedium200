package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.ProductDTO;
import java.util.List;

/**
 * Service interface for product recommendations.
 * This interface provides methods to get various types of product recommendations
 * based on different criteria such as related products, frequently bought together,
 * personalized recommendations, popular products, and trending products.
 */
public interface RecommendationService {
    
    /**
     * Gets related products for a given product.
     * 
     * @param productId The ID of the product to find related products for
     * @param limit Maximum number of related products to return
     * @return A list of related products, limited to the specified count
     */
    List<ProductDTO> getRelatedProducts(Long productId, int limit);
    
    /**
     * Gets products that are frequently bought together with a given product.
     * This is typically based on order history analysis.
     * 
     * @param productId The ID of the product to find frequently bought together products for
     * @param limit Maximum number of products to return
     * @return A list of products frequently bought together with the specified product
     */
    List<ProductDTO> getFrequentlyBoughtTogether(Long productId, int limit);
    
    /**
     * Gets personalized product recommendations for a specific user.
     * Recommendations are generated based on user browsing history, purchase history,
     * and other user-specific factors.
     * 
     * @param userId The ID of the user to get personalized recommendations for
     * @param limit Maximum number of recommendations to return
     * @return A list of personalized product recommendations for the user
     * 
     * TODO: Consider implementing recommendation caching to improve performance
     */
    List<ProductDTO> getPersonalizedRecommendations(Long userId, int limit);
    
    /**
     * Gets popular products within a specific category.
     * Popularity can be determined by various factors such as sales volume,
     * review ratings, or view counts.
     * 
     * @param categoryId The ID of the category to get popular products from
     * @param limit Maximum number of popular products to return
     * @return A list of popular products within the specified category
     * 
     * FIXME: Need to define consistent popularity metrics across the application
     */
    List<ProductDTO> getPopularProducts(Long categoryId, int limit);
    
    /**
     * Gets currently trending products across all categories.
     * Trending products are determined by recent popularity surges,
     * typically based on a combination of recent views, sales, and social media mentions.
     * 
     * @param limit Maximum number of trending products to return
     * @return A list of currently trending products
     */
    List<ProductDTO> getTrendingProducts(int limit);
}