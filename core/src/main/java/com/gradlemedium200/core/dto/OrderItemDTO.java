package com.gradlemedium200.core.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Data transfer object for OrderItem entity.
 * Represents an item within an order.
 */
public class OrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long productId;
    private ProductDTO product;
    private Integer quantity;
    private BigDecimal pricePerUnit;
    private BigDecimal totalPrice;
    
    /**
     * Default constructor.
     */
    public OrderItemDTO() {
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param id ID of the order item
     * @param product Product information
     * @param quantity Quantity of the product
     * @param pricePerUnit Price per unit of the product
     */
    public OrderItemDTO(Long id, ProductDTO product, Integer quantity, BigDecimal pricePerUnit) {
        this.id = id;
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.calculateTotalPrice();
    }
    
    /**
     * Constructor with all fields.
     * 
     * @param id ID of the order item
     * @param productId ID of the product
     * @param product Product information
     * @param quantity Quantity of the product
     * @param pricePerUnit Price per unit of the product
     * @param totalPrice Total price of the order item
     */
    public OrderItemDTO(Long id, Long productId, ProductDTO product, 
                       Integer quantity, BigDecimal pricePerUnit, BigDecimal totalPrice) {
        this.id = id;
        this.productId = productId;
        this.product = product;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.totalPrice = totalPrice;
    }
    
    /**
     * Calculate the total price based on quantity and price per unit.
     */
    private void calculateTotalPrice() {
        if (quantity != null && pricePerUnit != null) {
            this.totalPrice = pricePerUnit.multiply(new BigDecimal(quantity));
        } else {
            // TODO: Handle case where either quantity or pricePerUnit is null
            this.totalPrice = BigDecimal.ZERO;
        }
    }

    // Getters and Setters
    
    /**
     * Get the ID of the order item.
     * 
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the ID of the order item.
     * 
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the ID of the product.
     * 
     * @return the productId
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Set the ID of the product.
     * 
     * @param productId the productId to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get the product information.
     * 
     * @return the product
     */
    public ProductDTO getProduct() {
        return product;
    }

    /**
     * Set the product information.
     * 
     * @param product the product to set
     */
    public void setProduct(ProductDTO product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
    }

    /**
     * Get the quantity of the product.
     * 
     * @return the quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Set the quantity of the product and recalculate the total price.
     * 
     * @param quantity the quantity to set
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateTotalPrice();
    }

    /**
     * Get the price per unit of the product.
     * 
     * @return the pricePerUnit
     */
    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    /**
     * Set the price per unit of the product and recalculate the total price.
     * 
     * @param pricePerUnit the pricePerUnit to set
     */
    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
        calculateTotalPrice();
    }

    /**
     * Get the total price of the order item.
     * 
     * @return the totalPrice
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * Set the total price of the order item.
     * 
     * @param totalPrice the totalPrice to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    @Override
    public String toString() {
        return "OrderItemDTO{" +
                "id=" + id +
                ", productId=" + productId +
                ", product=" + (product != null ? product.getName() : null) +
                ", quantity=" + quantity +
                ", pricePerUnit=" + pricePerUnit +
                ", totalPrice=" + totalPrice +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        OrderItemDTO that = (OrderItemDTO) o;
        
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        return productId != null ? productId.equals(that.productId) : that.productId == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (productId != null ? productId.hashCode() : 0);
        return result;
    }
}