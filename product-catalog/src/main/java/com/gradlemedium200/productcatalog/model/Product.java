package com.gradlemedium200.productcatalog.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.gradlemedium200.core.model.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing a product in the catalog.
 * 
 * A product is a central entity in the product catalog module that can be 
 * categorized, inventoried, priced and reviewed.
 */
@Entity
@Table(name = "products")
@Data
@EqualsAndHashCode(callSuper = true)
public class Product extends BaseEntity {

    @Column(nullable = false)
    private String name;
    
    @Column(length = 2000)
    private String description;
    
    @Column(unique = true, nullable = false)
    private String sku;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal basePrice;
    
    private String imageUrl;
    
    private Double weight;
    
    private String dimensions;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    
    @Column(nullable = false)
    private boolean active = true;
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductReview> reviews = new ArrayList<>();
    
    /**
     * Gets the product price.
     * This is an alias for basePrice to make it compatible with order-management module.
     *
     * @return the product price
     */
    public BigDecimal getPrice() {
        return basePrice;
    }
    
    /**
     * Sets the product price.
     * This is an alias for basePrice to make it compatible with order-management module.
     *
     * @param price the product price
     */
    public void setPrice(BigDecimal price) {
        this.basePrice = price;
    }
    
    /**
     * Calculates the discounted price based on active price rules.
     * 
     * This method simulates a moderately complex discounting logic with
     * different discount strategies based on product characteristics.
     * 
     * @return the discounted price of the product
     */
    public BigDecimal getDiscountedPrice() {
        // Simple implementation for now
        // In a real application, this would fetch active price rules from a repository
        // and apply them based on priority, date validity, etc.
        
        BigDecimal discountedPrice = basePrice;
        
        // Apply category-based discount if applicable
        if (category != null && category.isActive()) {
            // Simulate a 5% discount for products in active categories
            BigDecimal categoryDiscount = basePrice.multiply(new BigDecimal("0.05"));
            discountedPrice = discountedPrice.subtract(categoryDiscount);
        }
        
        // Apply volume-based discount for heavy items
        if (weight != null && weight > 10.0) {
            // Heavier items get additional 3% discount
            BigDecimal weightDiscount = basePrice.multiply(new BigDecimal("0.03"));
            discountedPrice = discountedPrice.subtract(weightDiscount);
        }
        
        // Apply time-based promotional discount (simulated)
        // In a real system, this would check against current promotions
        if (sku.startsWith("PROMO")) {
            BigDecimal promoDiscount = basePrice.multiply(new BigDecimal("0.10"));
            discountedPrice = discountedPrice.subtract(promoDiscount);
        }
        
        // Ensure we don't go below a minimum margin (e.g., 70% of base price)
        BigDecimal minimumPrice = basePrice.multiply(new BigDecimal("0.70"));
        if (discountedPrice.compareTo(minimumPrice) < 0) {
            discountedPrice = minimumPrice;
        }
        
        return discountedPrice;
    }
    
    /**
     * Calculates the average rating from all product reviews.
     * 
     * @return the average rating or null if no reviews exist
     */
    public Double getAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            return null;
        }
        
        // Using Java 8 streams to calculate average
        OptionalDouble average = reviews.stream()
                .filter(Objects::nonNull)
                .filter(review -> review.isApproved()) // Only consider approved reviews
                .mapToInt(ProductReview::getRating)
                .average();
        
        return average.isPresent() ? average.getAsDouble() : null;
    }
    
    /**
     * Adds a new review to this product.
     * 
     * @param review the review to add
     * @return true if the review was added, false otherwise
     */
    public boolean addReview(ProductReview review) {
        if (review == null) {
            return false;
        }
        
        // Set the product reference on the review
        review.setProduct(this);
        
        // Add the review to our list
        return this.reviews.add(review);
    }
    
    /**
     * Checks if this product has any approved reviews.
     * 
     * @return true if the product has approved reviews, false otherwise
     */
    public boolean hasApprovedReviews() {
        if (reviews == null || reviews.isEmpty()) {
            return false;
        }
        
        return reviews.stream()
                .anyMatch(review -> review.isApproved());
    }
    
    /**
     * Calculates the highest rated review score for this product.
     * 
     * @return the highest rating or null if no reviews exist
     */
    public Integer getHighestRating() {
        if (reviews == null || reviews.isEmpty()) {
            return null;
        }
        
        return reviews.stream()
                .filter(Objects::nonNull)
                .filter(ProductReview::isApproved)
                .mapToInt(ProductReview::getRating)
                .max()
                .orElse(0);
    }
    
    /**
     * Checks if the product is new (added within the last 30 days).
     * 
     * @return true if the product is new, false otherwise
     * @deprecated Use the isRecentlyAdded() method instead which provides more flexibility
     */
    @Deprecated
    public boolean isNew() {
        // TODO: Implement logic to check if the product was created in the last 30 days
        // FIXME: This needs to use createdAt from BaseEntity, but direct field access may be an issue
        return false;
    }
}