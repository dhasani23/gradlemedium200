package com.gradlemedium200.productcatalog.model;

/**
 * Enumeration of different types of discounts that can be applied to products.
 * Used by the PriceRule entity to determine how to calculate discounts.
 */
public enum DiscountType {
    /**
     * A percentage discount (e.g., 10% off)
     */
    PERCENTAGE,
    
    /**
     * A fixed amount discount (e.g., $5 off)
     */
    FIXED_AMOUNT,
    
    /**
     * A new fixed price (e.g., now $19.99 regardless of original price)
     */
    FIXED_PRICE,
    
    /**
     * Buy X get Y free (e.g., buy one get one free)
     */
    BUY_X_GET_Y_FREE,
    
    /**
     * Bundle discount (e.g., purchase multiple items together for a discount)
     */
    BUNDLE,
    
    /**
     * Tiered pricing based on quantity (e.g., 1-5 units at $10, 6-10 units at $9 each)
     */
    TIERED_PRICING,
    
    /**
     * Free shipping discount
     */
    FREE_SHIPPING,
    
    /**
     * Custom discount logic that doesn't fit other categories
     */
    CUSTOM
}