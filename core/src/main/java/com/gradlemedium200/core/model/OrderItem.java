package com.gradlemedium200.core.model;

import java.math.BigDecimal;

/**
 * Core domain entity representing an order item in the system.
 * An order item links a product to an order with quantity and price information.
 */
public class OrderItem extends BaseEntity {
    
    private Order order;
    private Product product;
    private int quantity;
    private BigDecimal price;
    private BigDecimal subtotal;
    
    /**
     * Default constructor
     */
    public OrderItem() {
    }
    
    /**
     * Creates a new order item with the specified product and quantity
     * 
     * @param product The product for this order item
     * @param quantity The quantity of the product
     */
    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.price = product.getPrice();
        calculateSubtotal();
    }
    
    /**
     * Calculates the subtotal for this order item
     */
    public void calculateSubtotal() {
        this.subtotal = this.price.multiply(BigDecimal.valueOf(quantity));
    }
    
    /**
     * Returns the order this item belongs to
     * 
     * @return The order
     */
    public Order getOrder() {
        return order;
    }
    
    /**
     * Sets the order this item belongs to
     * 
     * @param order The order to set
     */
    public void setOrder(Order order) {
        this.order = order;
    }
    
    /**
     * Returns the product for this order item
     * 
     * @return The product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Sets the product for this order item
     * 
     * @param product The product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Returns the quantity of the product
     * 
     * @return The quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity of the product and recalculates subtotal
     * 
     * @param quantity The quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }
    
    /**
     * Returns the price of the product at the time of order creation
     * 
     * @return The price
     */
    public BigDecimal getPrice() {
        return price;
    }
    
    /**
     * Sets the price of the product and recalculates subtotal
     * 
     * @param price The price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
        calculateSubtotal();
    }
    
    /**
     * Returns the subtotal for this order item
     * 
     * @return The subtotal
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    /**
     * Sets the subtotal for this order item
     * 
     * @param subtotal The subtotal to set
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getName() : "null") +
                ", quantity=" + quantity +
                ", price=" + price +
                ", subtotal=" + subtotal +
                '}';
    }
}