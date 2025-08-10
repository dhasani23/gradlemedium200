package com.gradlemedium200.core.event;

import com.gradlemedium200.core.model.Product;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Event fired when a product is created in the system.
 * This event contains essential information about the created product
 * and can be used by various components to react to product creation.
 * 
 * @since 1.0
 */
public class ProductCreatedEvent extends DomainEvent {
    
    /**
     * ID of the created product
     */
    private final Long productId;
    
    /**
     * Name of the created product
     */
    private final String productName;
    
    /**
     * SKU (Stock Keeping Unit) of the created product
     */
    private final String sku;
    
    /**
     * Price of the created product
     */
    private final BigDecimal price;
    
    /**
     * Creates a new ProductCreatedEvent with the specified product details.
     * 
     * @param product The Product entity that was created
     */
    public ProductCreatedEvent(Product product) {
        this(null, product.getName(), product.getSku(), product.getPrice());
        // FIXME: Product model doesn't have an ID field, consider adding one or using SKU as identifier
    }
    
    /**
     * Creates a new ProductCreatedEvent with the specified details.
     * 
     * @param productId ID of the created product
     * @param productName Name of the created product
     * @param sku SKU of the created product
     * @param price Price of the created product
     */
    public ProductCreatedEvent(Long productId, String productName, String sku, BigDecimal price) {
        super(UUID.randomUUID().toString(), System.currentTimeMillis(), "product-service");
        
        this.productId = productId; // Can be null if using SKU as primary identifier
        this.productName = Objects.requireNonNull(productName, "productName cannot be null");
        this.sku = Objects.requireNonNull(sku, "sku cannot be null");
        this.price = Objects.requireNonNull(price, "price cannot be null");
        
        // Validate price is not negative
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Product price cannot be negative");
        }
    }
    
    /**
     * Returns the ID of the created product.
     * 
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Returns the name of the created product.
     * 
     * @return The product name
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Returns the SKU of the created product.
     * 
     * @return The product SKU
     */
    public String getSku() {
        return sku;
    }
    
    /**
     * Returns the price of the created product.
     * 
     * @return The product price
     */
    public BigDecimal getPrice() {
        return price;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "ProductCreatedEvent[" +
                "eventId='" + getEventId() + "', " +
                "timestamp=" + getTimestamp() + ", " +
                "source='" + getSource() + "', " +
                "productId=" + productId + ", " +
                "productName='" + productName + "', " +
                "sku='" + sku + "', " +
                "price=" + price +
                "]";
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        ProductCreatedEvent that = (ProductCreatedEvent) o;
        
        if (!Objects.equals(productId, that.productId)) return false;
        if (!productName.equals(that.productName)) return false;
        if (!sku.equals(that.sku)) return false;
        return price.equals(that.price);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (productId != null ? productId.hashCode() : 0);
        result = 31 * result + productName.hashCode();
        result = 31 * result + sku.hashCode();
        result = 31 * result + price.hashCode();
        return result;
    }
    
    /**
     * Utility method to create an event from an existing product.
     * 
     * @param product The product that was created
     * @param productId The product ID to use (since it might not be in the Product class)
     * @return A new ProductCreatedEvent
     */
    public static ProductCreatedEvent fromProduct(Product product, Long productId) {
        return new ProductCreatedEvent(
            productId,
            product.getName(),
            product.getSku(),
            product.getPrice()
        );
    }
    
    // TODO: Add method to convert this event to a notification payload
    // TODO: Consider adding additional product metadata that might be useful for consumers
}