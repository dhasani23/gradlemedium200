package com.gradlemedium200.productcatalog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

/**
 * Configuration class for the product catalog module.
 * 
 * This class defines the Spring configuration for the product catalog module,
 * including cache management, entity scanning, and repository configurations.
 * It enables caching to improve performance for frequently accessed product data
 * and configures the necessary Spring Data JPA components.
 */
@Configuration
@EnableCaching
@EntityScan(basePackages = "com.gradlemedium200.productcatalog.model")
@EnableJpaRepositories(basePackages = "com.gradlemedium200.productcatalog.repository")
public class ProductCatalogConfig {
    
    /**
     * Configures the cache manager for the product catalog.
     * 
     * This method sets up a concurrent map-based cache manager with caches for
     * various product catalog entities to improve read performance by caching 
     * frequently accessed data.
     * 
     * @return A configured CacheManager instance
     */
    @Bean
    public CacheManager cacheManager() {
        // Create a concurrent map cache manager for better performance
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // Configure specific cache names for different entity types
        cacheManager.setCacheNames(java.util.Arrays.asList(
            "products",          // Cache for product entities
            "categories",        // Cache for category entities
            "inventory",         // Cache for inventory data
            "productReviews",    // Cache for product reviews
            "searchResults"      // Cache for search results
        ));
        
        // TODO: Consider implementing a more sophisticated caching solution for production use
        // FIXME: Add cache eviction policies to prevent memory issues with large datasets
        
        // Apply some basic configurations to the cache manager
        cacheManager.setAllowNullValues(false);  // Don't cache null values
        
        return cacheManager;
    }
}