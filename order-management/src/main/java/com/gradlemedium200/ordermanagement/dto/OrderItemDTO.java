package com.gradlemedium200.ordermanagement.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data Transfer Object representing an order item for API responses and requests.
 * This class is used to transfer order item data between the service layer and client.
 * 
 * @author GradleMedium200 Team
 */
public class OrderItemDTO {
    
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal pricePerUnit;
    private BigDecimal totalPrice;

    /**
     * Default constructor for OrderItemDTO.
     */
    public OrderItemDTO() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Constructor with all fields for OrderItemDTO.
     * 
     * @param id Identifier for the order item
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product ordered
     * @param pricePerUnit Price per unit of the product
     * @param totalPrice Total price for this item (quantity * pricePerUnit)
     */
    public OrderItemDTO(Long id, Long productId, String productName, int quantity, 
                        BigDecimal pricePerUnit, BigDecimal totalPrice) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.totalPrice = totalPrice;
    }

    /**
     * Partial constructor for OrderItemDTO when ID is not available yet.
     * Calculates total price automatically.
     * 
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product ordered
     * @param pricePerUnit Price per unit of the product
     */
    public OrderItemDTO(Long productId, String productName, int quantity, BigDecimal pricePerUnit) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        // Calculate total price
        this.totalPrice = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * @return the id of the order item
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id the order item id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * @param productId the product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * @param productName the product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * @return the quantity ordered
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        // Recalculate total price when quantity changes
        if (pricePerUnit != null) {
            this.totalPrice = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
        }
    }

    /**
     * @return the price per unit
     */
    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    /**
     * @param pricePerUnit the price per unit to set
     */
    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
        // Recalculate total price when price per unit changes
        if (pricePerUnit != null) {
            this.totalPrice = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
        }
    }

    /**
     * @return the total price for this item
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * @param totalPrice the total price to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Calculate and update the total price based on current quantity and price per unit.
     * 
     * @return the calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (pricePerUnit == null || quantity <= 0) {
            // FIXME: Consider how to handle invalid price or quantity scenarios
            return BigDecimal.ZERO;
        }
        
        this.totalPrice = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
        return this.totalPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        OrderItemDTO that = (OrderItemDTO) o;
        
        return quantity == that.quantity &&
               Objects.equals(id, that.id) &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(productName, that.productName) &&
               Objects.equals(pricePerUnit, that.pricePerUnit) &&
               Objects.equals(totalPrice, that.totalPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, productName, quantity, pricePerUnit, totalPrice);
    }

    @Override
    public String toString() {
        return "OrderItemDTO{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", pricePerUnit=" + pricePerUnit +
                ", totalPrice=" + totalPrice +
                '}';
    }
}