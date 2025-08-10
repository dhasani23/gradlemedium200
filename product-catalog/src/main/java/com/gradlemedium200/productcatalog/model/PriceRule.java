package com.gradlemedium200.productcatalog.model;

import com.gradlemedium200.core.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity class representing pricing rules for products in the catalog.
 * Price rules define various types of discounts that can be applied to products
 * or product categories based on specific conditions.
 */
@Entity
@Table(name = "price_rules")
@Data
@EqualsAndHashCode(callSuper = true)
public class PriceRule extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false)
    private DiscountType discountType;

    @Column(name = "discount_value", precision = 10, scale = 2, nullable = false)
    private BigDecimal discountValue;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "priority", nullable = false)
    private int priority;

    @Column(name = "minimum_quantity", nullable = false)
    private int minimumQuantity;

    @Column(name = "maximum_quantity")
    private int maximumQuantity;

    /**
     * Checks if this rule applies to the given product and quantity.
     * 
     * @param product  the product to check against
     * @param quantity the quantity being purchased
     * @return true if the rule is applicable, false otherwise
     */
    public boolean isApplicable(Product product, int quantity) {
        if (!isActive()) {
            return false;
        }

        // Check quantity constraints
        if (quantity < minimumQuantity) {
            return false;
        }
        
        if (maximumQuantity > 0 && quantity > maximumQuantity) {
            return false;
        }

        // Product-specific rule check
        if (this.product != null) {
            return this.product.getId().equals(product.getId());
        }
        
        // Category-based rule check
        if (this.category != null) {
            // Direct category match
            if (product.getCategory() != null && 
                this.category.getId().equals(product.getCategory().getId())) {
                return true;
            }
            
            // TODO: Implement hierarchical category check for parent categories
            // This would require traversing up the category hierarchy to check
            // if any parent category matches this.category
        }
        
        // If neither product nor category is specified, this is a global rule
        return this.product == null && this.category == null;
    }

    /**
     * Calculates the discount amount based on the base price.
     * The calculation depends on the discount type.
     *
     * @param basePrice the original price before discount
     * @return the amount to be discounted
     */
    public BigDecimal calculateDiscount(BigDecimal basePrice) {
        if (basePrice == null || !isActive()) {
            return BigDecimal.ZERO;
        }

        switch (discountType) {
            case PERCENTAGE:
                // For percentage discount, calculate the percentage of base price
                return basePrice.multiply(discountValue.divide(new BigDecimal(100)));
                
            case FIXED_AMOUNT:
                // For fixed amount, return the discount value, but not more than the base price
                return discountValue.min(basePrice);
                
            case FIXED_PRICE:
                // For fixed price, discount is the difference between base price and discount value
                // But only if the fixed price is lower than the base price
                if (basePrice.compareTo(discountValue) > 0) {
                    return basePrice.subtract(discountValue);
                }
                return BigDecimal.ZERO;
                
            case BUY_X_GET_Y_FREE:
                // FIXME: Implement proper calculation for buy X get Y free
                // This requires quantity information which isn't available in this method
                return BigDecimal.ZERO;
                
            case BUNDLE:
            case TIERED_PRICING:
            case FREE_SHIPPING:
            case CUSTOM:
                // FIXME: These discount types require more complex logic
                // and potentially additional data that isn't available in this method
                return BigDecimal.ZERO;
                
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * Checks if this rule is currently active based on dates and active flag.
     *
     * @return true if the rule is active and current date is within the rule's date range
     */
    public boolean isActive() {
        if (!active) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // Check start date if defined
        if (startDate != null && now.isBefore(startDate)) {
            return false;
        }
        
        // Check end date if defined
        if (endDate != null && now.isAfter(endDate)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Activates this price rule.
     */
    public void activate() {
        this.active = true;
    }
    
    /**
     * Deactivates this price rule.
     */
    public void deactivate() {
        this.active = false;
    }
    
    /**
     * Sets the date range for this price rule.
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @throws IllegalArgumentException if endDate is before startDate
     */
    public void setDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    /**
     * Checks if this rule has higher priority than another rule.
     * 
     * @param other the other price rule
     * @return true if this rule has higher priority
     */
    public boolean hasHigherPriorityThan(PriceRule other) {
        return this.priority < other.priority; // Lower number means higher priority
    }
}