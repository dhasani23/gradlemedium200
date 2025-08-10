package com.gradlemedium200.webapi.model.request;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Request model for product creation and update operations.
 * 
 * This class contains all the fields needed to create or update a product in the system.
 * It includes validation annotations to ensure data integrity.
 */
public class ProductRequest {
    
    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;
    
    @NotBlank(message = "Product description is required")
    @Size(min = 10, max = 1000, message = "Product description must be between 10 and 1000 characters")
    private String description;
    
    @NotBlank(message = "SKU is required")
    @Size(min = 3, max = 50, message = "SKU must be between 3 and 50 characters")
    private String sku;
    
    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be greater than zero")
    private BigDecimal basePrice;
    
    private String imageUrl;
    
    private Double weight;
    
    private String dimensions;
    
    @NotNull(message = "Category ID is required")
    private Long categoryId;
    
    private boolean active = true;
    
    /**
     * Default constructor.
     */
    public ProductRequest() {
    }
    
    /**
     * Constructor with all fields.
     * 
     * @param name Product name
     * @param description Product description
     * @param sku Stock Keeping Unit
     * @param basePrice Base price
     * @param imageUrl URL to product image
     * @param weight Product weight in kilograms
     * @param dimensions Product dimensions
     * @param categoryId ID of the product category
     * @param active Whether the product is active
     */
    public ProductRequest(String name, String description, String sku, BigDecimal basePrice, 
            String imageUrl, Double weight, String dimensions, Long categoryId, boolean active) {
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.basePrice = basePrice;
        this.imageUrl = imageUrl;
        this.weight = weight;
        this.dimensions = dimensions;
        this.categoryId = categoryId;
        this.active = active;
    }

    /**
     * Gets the product name.
     * 
     * @return The product name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the product name.
     * 
     * @param name The product name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the product description.
     * 
     * @return The product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the product description.
     * 
     * @param description The product description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the product SKU.
     * 
     * @return The product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets the product SKU.
     * 
     * @param sku The product SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Gets the product base price.
     * 
     * @return The product base price
     */
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    /**
     * Sets the product base price.
     * 
     * @param basePrice The product base price
     */
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    /**
     * Gets the product image URL.
     * 
     * @return The product image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Sets the product image URL.
     * 
     * @param imageUrl The product image URL
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Gets the product weight.
     * 
     * @return The product weight in kilograms
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * Sets the product weight.
     * 
     * @param weight The product weight in kilograms
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }

    /**
     * Gets the product dimensions.
     * 
     * @return The product dimensions
     */
    public String getDimensions() {
        return dimensions;
    }

    /**
     * Sets the product dimensions.
     * 
     * @param dimensions The product dimensions
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    /**
     * Gets the product category ID.
     * 
     * @return The product category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the product category ID.
     * 
     * @param categoryId The product category ID
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Checks if the product is active.
     * 
     * @return True if the product is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets whether the product is active.
     * 
     * @param active Whether the product is active
     */
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Returns a string representation of this ProductRequest.
     * 
     * @return A string containing the product name and SKU
     */
    @Override
    public String toString() {
        return "ProductRequest{" +
                "name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", basePrice=" + basePrice +
                ", categoryId=" + categoryId +
                '}';
    }
    
    // TODO: Add validation method to check if SKU follows required format
    // FIXME: Consider adding product attribute handling for flexible product attributes
}