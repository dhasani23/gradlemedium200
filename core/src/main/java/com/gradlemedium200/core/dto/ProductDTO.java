package com.gradlemedium200.core.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data transfer object for Product entity.
 * This class is used to transfer product data between layers of the application.
 */
public class ProductDTO {
    
    private Long id;
    private String name;
    private String description;
    private String sku;
    private BigDecimal price;
    private String category;
    private String imageUrl;
    private boolean active;
    private int inventory;
    
    /**
     * Default constructor
     */
    public ProductDTO() {
        // Default constructor
    }
    
    /**
     * Constructs a new ProductDTO with all fields
     *
     * @param id Product ID
     * @param name Product name
     * @param description Product description
     * @param sku Stock keeping unit
     * @param price Product price
     * @param category Product category
     * @param imageUrl URL to product image
     * @param active Product status
     * @param inventory Current inventory level
     */
    public ProductDTO(Long id, String name, String description, String sku, 
                    BigDecimal price, String category, String imageUrl, 
                    boolean active, int inventory) {
        this.id = id;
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
     * Get the product ID
     * @return The product ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the product ID
     * @param id The product ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the product name
     * @return The product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set the product name
     * @param name The product name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get the product description
     * @return The product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set the product description
     * @param description The product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get the product SKU (Stock Keeping Unit)
     * @return The product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set the product SKU (Stock Keeping Unit)
     * @param sku The product SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get the product price
     * @return The product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set the product price
     * @param price The product price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get the product category
     * @return The product category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Set the product category
     * @param category The product category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Get the URL to the product image
     * @return The URL to the product image
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Set the URL to the product image
     * @param imageUrl The URL to the product image to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Check if the product is active
     * @return true if the product is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Set the product status
     * @param active The product status to set
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Get the current inventory level
     * @return The current inventory level
     */
    public int getInventory() {
        return inventory;
    }

    /**
     * Set the current inventory level
     * @param inventory The inventory level to set
     */
    public void setInventory(int inventory) {
        this.inventory = inventory;
    }
    
    /**
     * Calculates if the product is in stock based on inventory level
     * 
     * @return true if the product has inventory greater than 0, false otherwise
     */
    public boolean isInStock() {
        return inventory > 0;
    }
    
    /**
     * Calculates if the product is available for purchase
     * 
     * @return true if the product is active and in stock, false otherwise
     */
    public boolean isAvailable() {
        return active && isInStock();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDTO that = (ProductDTO) o;
        return active == that.active &&
                inventory == that.inventory &&
                Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(description, that.description) &&
                Objects.equals(sku, that.sku) &&
                Objects.equals(price, that.price) &&
                Objects.equals(category, that.category) &&
                Objects.equals(imageUrl, that.imageUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, sku, price, category, imageUrl, active, inventory);
    }

    @Override
    public String toString() {
        return "ProductDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", active=" + active +
                ", inventory=" + inventory +
                '}';
    }
    
    /**
     * Builder class for creating ProductDTO instances
     */
    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private String sku;
        private BigDecimal price;
        private String category;
        private String imageUrl;
        private boolean active = true; // Default value
        private int inventory = 0;     // Default value
        
        /**
         * Set the product ID
         * @param id The product ID
         * @return This builder for method chaining
         */
        public Builder withId(Long id) {
            this.id = id;
            return this;
        }
        
        /**
         * Set the product name
         * @param name The product name
         * @return This builder for method chaining
         */
        public Builder withName(String name) {
            this.name = name;
            return this;
        }
        
        /**
         * Set the product description
         * @param description The product description
         * @return This builder for method chaining
         */
        public Builder withDescription(String description) {
            this.description = description;
            return this;
        }
        
        /**
         * Set the product SKU
         * @param sku The product SKU
         * @return This builder for method chaining
         */
        public Builder withSku(String sku) {
            this.sku = sku;
            return this;
        }
        
        /**
         * Set the product price
         * @param price The product price
         * @return This builder for method chaining
         */
        public Builder withPrice(BigDecimal price) {
            this.price = price;
            return this;
        }
        
        /**
         * Set the product category
         * @param category The product category
         * @return This builder for method chaining
         */
        public Builder withCategory(String category) {
            this.category = category;
            return this;
        }
        
        /**
         * Set the URL to the product image
         * @param imageUrl The URL to the product image
         * @return This builder for method chaining
         */
        public Builder withImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }
        
        /**
         * Set the product status
         * @param active The product status
         * @return This builder for method chaining
         */
        public Builder withActive(boolean active) {
            this.active = active;
            return this;
        }
        
        /**
         * Set the current inventory level
         * @param inventory The current inventory level
         * @return This builder for method chaining
         */
        public Builder withInventory(int inventory) {
            this.inventory = inventory;
            return this;
        }
        
        /**
         * Build the ProductDTO instance
         * @return A new ProductDTO instance with the builder values
         */
        public ProductDTO build() {
            // TODO: Add validation for required fields if needed
            return new ProductDTO(id, name, description, sku, price, category, 
                                imageUrl, active, inventory);
        }
    }
}