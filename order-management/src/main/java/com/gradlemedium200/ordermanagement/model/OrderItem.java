package com.gradlemedium200.ordermanagement.model;

import com.gradlemedium200.core.model.BaseEntity;
import com.gradlemedium200.productcatalog.model.Product;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entity representing an individual item in an order with quantity and pricing details.
 * This class maintains information about products ordered, their quantities, and pricing
 * at the time of order placement.
 */
public class OrderItem extends BaseEntity {
    
    /**
     * The order this item belongs to.
     * Establishes a bidirectional relationship with the Order entity.
     */
    private Order order;
    
    /**
     * The product associated with this order item.
     * References a product from the product catalog.
     */
    private Product product;
    
    /**
     * Quantity of the product ordered.
     * Must be a positive integer.
     */
    private int quantity;
    
    /**
     * Price per unit of the product at the time of order.
     * This is stored separately from the product price to preserve
     * historical pricing information, as product prices may change over time.
     */
    private BigDecimal pricePerUnit;
    
    /**
     * Total price for this item (quantity * pricePerUnit).
     * This is calculated and stored for efficiency in order total calculations.
     */
    private BigDecimal totalPrice;
    
    /**
     * Default constructor for JPA/ORM frameworks.
     */
    public OrderItem() {
        // Required by JPA
    }
    
    /**
     * Constructs an OrderItem with the specified order, product, and quantity.
     * The price per unit is taken from the product's current price and the total
     * price is calculated.
     *
     * @param order    The order this item belongs to
     * @param product  The product being ordered
     * @param quantity The quantity of the product
     */
    public OrderItem(Order order, Product product, int quantity) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.pricePerUnit = product.getPrice();
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Constructs an OrderItem with the specified order, product, quantity, and price per unit.
     * This constructor allows setting a custom price per unit different from the product's current price.
     *
     * @param order       The order this item belongs to
     * @param product     The product being ordered
     * @param quantity    The quantity of the product
     * @param pricePerUnit The price per unit to use
     */
    public OrderItem(Order order, Product product, int quantity, BigDecimal pricePerUnit) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Calculates the total price for this order item as quantity multiplied by price per unit.
     *
     * @return The calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (quantity <= 0 || pricePerUnit == null) {
            return BigDecimal.ZERO;
        }
        return pricePerUnit.multiply(BigDecimal.valueOf(quantity));
    }
    
    /**
     * Updates the quantity of this item and recalculates the total price.
     * If the quantity is zero or negative, a warning will be logged and the quantity
     * will be set to 1.
     *
     * @param quantity The new quantity value
     */
    public void updateQuantity(int quantity) {
        // TODO: Consider adding validation for negative quantities
        if (quantity <= 0) {
            // FIXME: Handle negative or zero quantities properly, maybe throw an exception
            this.quantity = 1;
        } else {
            this.quantity = quantity;
        }
        this.totalPrice = calculateTotalPrice();
    }
    
    /**
     * Gets the order this item belongs to.
     *
     * @return The order
     */
    public Order getOrder() {
        return order;
    }
    
    /**
     * Sets the order this item belongs to.
     *
     * @param order The order to set
     */
    public void setOrder(Order order) {
        this.order = order;
    }
    
    /**
     * Gets the product associated with this order item.
     *
     * @return The product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Sets the product associated with this order item.
     *
     * @param product The product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Gets the quantity of the product ordered.
     *
     * @return The quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity of the product ordered.
     * Note: This does not recalculate the total price. Use updateQuantity() instead.
     *
     * @param quantity The quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    /**
     * Gets the price per unit of the product at the time of order.
     *
     * @return The price per unit
     */
    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }
    
    /**
     * Sets the price per unit of the product.
     * Note: This does not recalculate the total price.
     *
     * @param pricePerUnit The price per unit to set
     */
    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }
    
    /**
     * Gets the total price for this item.
     *
     * @return The total price
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * Sets the total price for this item.
     * Note: This is typically calculated internally and not set directly.
     *
     * @param totalPrice The total price to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(getId(), orderItem.getId());
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
    
    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getId() : "null") +
                ", quantity=" + quantity +
                ", pricePerUnit=" + pricePerUnit +
                ", totalPrice=" + totalPrice +
                '}';
    }
}