package com.gradlemedium200.core.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Core domain entity representing a product in the system.
 * This class encapsulates all the attributes and behaviors associated with a product.
 */
public class Product extends BaseEntity {
    
    // Core product attributes
    private String name;
    private String description;
    private String sku;           // Stock keeping unit - unique product identifier
    private BigDecimal price;
    private String category;
    private String imageUrl;
    private boolean active;
    private int inventory;
    
    /**
     * Default constructor
     */
    public Product() {
        // Initialize with default values
        this.active = false;
        this.inventory = 0;
        this.price = BigDecimal.ZERO;
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param name The product name
     * @param description The product description
     * @param sku The stock keeping unit (unique identifier)
     * @param price The product price
     * @param category The product category
     */
    public Product(String name, String description, String sku, BigDecimal price, String category) {
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.price = price;
        this.category = category;
        this.active = false;
        this.inventory = 0;
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param name The product name
     * @param description The product description
     * @param sku The stock keeping unit (unique identifier)
     * @param price The product price
     * @param category The product category
     * @param imageUrl URL to the product image
     * @param active Whether the product is active
     * @param inventory Current inventory level
     */
    public Product(String name, String description, String sku, BigDecimal price, 
                  String category, String imageUrl, boolean active, int inventory) {
        this.name = name;
        this.description = description;
        this.sku = sku;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.active = active;
        this.inventory = inventory;
    }
    
    /**
     * Updates the inventory level of the product
     * 
     * @param quantity The quantity to add (positive) or remove (negative) from inventory
     */
    public void updateInventory(int quantity) {
        // Validate that the resulting inventory won't be negative
        if (this.inventory + quantity < 0) {
            // FIXME: Consider throwing an exception here instead of silently capping at 0
            this.inventory = 0;
        } else {
            this.inventory += quantity;
        }
    }
    
    /**
     * Checks if the product is currently in stock
     * 
     * @return true if the product is in stock (inventory > 0), false otherwise
     */
    public boolean isInStock() {
        return inventory > 0;
    }
    
    /**
     * Activates the product, making it available for sale
     */
    public void activate() {
        this.active = true;
    }
    
    /**
     * Deactivates the product, making it unavailable for sale
     */
    public void deactivate() {
        this.active = false;
    }
    
    /**
     * Updates the price of the product
     * 
     * @param newPrice The new price for the product
     * @throws IllegalArgumentException if the new price is null or negative
     */
    public void updatePrice(BigDecimal newPrice) {
        if (newPrice == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        
        if (newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        
        this.price = newPrice;
    }
    
    // Getters and Setters
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        // TODO: Add validation logic similar to updatePrice method
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getInventory() {
        return inventory;
    }

    public void setInventory(int inventory) {
        // Ensure inventory doesn't go below zero
        this.inventory = Math.max(0, inventory);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o) && getId() != null) return false;
        Product product = (Product) o;
        // SKU is the unique identifier, so we use it for equality
        return Objects.equals(sku, product.sku);
    }

    @Override
    public int hashCode() {
        // Use SKU as the basis for hashCode since it's the unique identifier
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", active=" + active +
                ", inventory=" + inventory +
                '}';
    }
}