package com.gradlemedium200.ordermanagement.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data Transfer Object representing a shopping cart item for API responses and requests.
 * Used to transfer cart item data between the service layer and the client.
 */
public class CartItemDTO {
    
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private BigDecimal totalPrice;
    
    /**
     * Default constructor
     */
    public CartItemDTO() {
        // Default constructor required for deserialization
    }
    
    /**
     * Parameterized constructor with all fields
     * 
     * @param id ID of the cart item
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product in the cart
     * @param price Price per unit of the product
     * @param totalPrice Total price for this cart item (quantity * price)
     */
    public CartItemDTO(Long id, Long productId, String productName, int quantity, BigDecimal price, BigDecimal totalPrice) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.totalPrice = totalPrice;
    }
    
    /**
     * Parameterized constructor without ID (for creating new cart items)
     * 
     * @param productId ID of the product
     * @param productName Name of the product
     * @param quantity Quantity of the product in the cart
     * @param price Price per unit of the product
     */
    public CartItemDTO(Long productId, String productName, int quantity, BigDecimal price) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.calculateTotalPrice();
    }
    
    /**
     * Calculates the total price based on quantity and unit price
     */
    public void calculateTotalPrice() {
        if (this.price != null && this.quantity > 0) {
            this.totalPrice = this.price.multiply(BigDecimal.valueOf(this.quantity));
        } else {
            // FIXME: Consider handling edge cases (null price or zero/negative quantity)
            this.totalPrice = BigDecimal.ZERO;
        }
    }

    /**
     * @return the id of the cart item
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id the cart item id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the productId
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * @param productId the productId to set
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
     * @return the quantity of the product in the cart
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        // TODO: Auto-recalculate totalPrice when quantity changes
        this.calculateTotalPrice();
    }

    /**
     * @return the price per unit of the product
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * @param price the price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
        // TODO: Auto-recalculate totalPrice when price changes
        this.calculateTotalPrice();
    }

    /**
     * @return the total price for this cart item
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItemDTO that = (CartItemDTO) o;
        return quantity == that.quantity &&
                Objects.equals(id, that.id) &&
                Objects.equals(productId, that.productId) &&
                Objects.equals(productName, that.productName) &&
                Objects.equals(price, that.price) &&
                Objects.equals(totalPrice, that.totalPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, productName, quantity, price, totalPrice);
    }

    @Override
    public String toString() {
        return "CartItemDTO{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", totalPrice=" + totalPrice +
                '}';
    }
}