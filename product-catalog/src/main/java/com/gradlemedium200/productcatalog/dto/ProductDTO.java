package com.gradlemedium200.productcatalog.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * Data Transfer Object for Product entities.
 * This class is responsible for transferring product data between layers
 * without exposing the internal representation of the domain objects.
 */
@Data
public class ProductDTO {
    
    private Long id;
    private String name;
    private String description;
    private String sku; // Stock Keeping Unit - unique identifier
    private BigDecimal basePrice;
    private BigDecimal price; // For API compatibility
    private BigDecimal discountedPrice;
    private String imageUrl;
    private Double weight; // Weight in kilograms
    private String dimensions;
    private Long categoryId;
    private String categoryName;
    private boolean active;
    private Double averageRating;
    private Integer reviewCount;
    private boolean inStock;
    private Integer stockQuantity;

    /**
     * Default constructor
     */
    public ProductDTO() {
        // Default constructor required for JSON/XML serialization
    }

    /**
     * Constructs a ProductDTO with essential information
     * 
     * @param id The product ID
     * @param name The product name
     * @param sku The product SKU
     * @param price The product price
     */
    public ProductDTO(Long id, String name, String sku, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.price = price;
        this.basePrice = price;
        this.active = true;
    }

    /**
     * Gets the price (alias for basePrice for backward compatibility)
     * 
     * @return The product price
     */
    public BigDecimal getPrice() {
        return this.basePrice;
    }
    
    /**
     * Sets the price (updates both price and basePrice for consistency)
     * 
     * @param price The product price
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
        this.basePrice = price;
    }

    /**
     * Checks if the product has a discount applied
     * 
     * @return true if the product has a discount, false otherwise
     */
    public boolean hasDiscount() {
        if (basePrice == null || discountedPrice == null) {
            return false;
        }
        return discountedPrice.compareTo(basePrice) < 0;
    }

    /**
     * Calculates the discount percentage if applicable
     * 
     * @return The discount percentage or 0 if no discount is applied
     */
    public double getDiscountPercentage() {
        if (!hasDiscount()) {
            return 0.0;
        }
        
        // Calculate discount percentage
        BigDecimal discount = basePrice.subtract(discountedPrice);
        return discount.multiply(new BigDecimal(100))
                .divide(basePrice, 2, BigDecimal.ROUND_HALF_UP)
                .doubleValue();
    }
    
    /**
     * Returns a descriptive string of the product's stock status
     * 
     * @return String describing the stock status
     */
    public String getStockStatus() {
        if (!inStock) {
            return "Out of Stock";
        } else if (stockQuantity != null && stockQuantity <= 5) {
            return "Low Stock: " + stockQuantity + " left";
        } else {
            return "In Stock";
        }
    }
    
    /**
     * Validates if the essential product information is present
     * 
     * @return true if the product has all essential information
     */
    public boolean isValid() {
        // FIXME: This validation might need to be more comprehensive based on business rules
        return name != null && !name.trim().isEmpty() 
                && sku != null && !sku.trim().isEmpty()
                && (basePrice != null || price != null);
    }
    
    /**
     * Creates a simplified representation of the product for list views
     * 
     * @return A simplified version of the current ProductDTO
     */
    public ProductDTO toSimplifiedDTO() {
        ProductDTO simplified = new ProductDTO();
        simplified.setId(this.id);
        simplified.setName(this.name);
        simplified.setSku(this.sku);
        simplified.setBasePrice(this.basePrice);
        simplified.setPrice(this.price);
        simplified.setDiscountedPrice(this.discountedPrice);
        simplified.setImageUrl(this.imageUrl);
        simplified.setCategoryId(this.categoryId);
        simplified.setCategoryName(this.categoryName);
        simplified.setInStock(this.inStock);
        // TODO: Consider what other fields should be included in the simplified view
        
        return simplified;
    }
}