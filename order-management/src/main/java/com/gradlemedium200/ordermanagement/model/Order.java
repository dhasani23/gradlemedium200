package com.gradlemedium200.ordermanagement.model;

import com.gradlemedium200.core.model.BaseEntity;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.usermanagement.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entity representing a customer order with order details, status, and relation to other entities.
 * This class tracks all order-related information including items ordered, pricing details,
 * shipping information, and the current status of the order in its lifecycle.
 */
public class Order extends BaseEntity {
    
    private String orderId; // Unique identifier for the order
    private User user; // User who placed the order
    private LocalDateTime orderDate; // Date and time when the order was placed
    private OrderStatus orderStatus; // Current status of the order
    private List<OrderItem> orderItems; // List of items included in the order
    private ShippingInfo shippingInfo; // Shipping information for the order
    private BigDecimal subtotal; // Subtotal of all items before tax and shipping
    private BigDecimal tax; // Tax amount applied to the order
    private BigDecimal shippingCost; // Cost of shipping for the order
    private BigDecimal discount; // Discount amount applied to the order
    private BigDecimal totalAmount; // Total amount of the order including all costs and discounts

    /**
     * Default constructor.
     */
    public Order() {
        this.orderItems = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.orderStatus = OrderStatus.CREATED;
        this.subtotal = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.shippingCost = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
    }

    /**
     * Constructor with user parameter.
     *
     * @param user the user who placed the order
     */
    public Order(User user) {
        this();
        this.user = user;
    }

    /**
     * Calculates the total amount of the order considering subtotal, tax, shipping cost and discounts.
     * The formula is: subtotal + tax + shippingCost - discount
     *
     * @return the total amount of the order
     */
    public BigDecimal calculateTotal() {
        // Calculate subtotal from all order items
        BigDecimal calculatedSubtotal = BigDecimal.ZERO;
        for (OrderItem item : orderItems) {
            calculatedSubtotal = calculatedSubtotal.add(item.getTotalPrice());
        }
        
        // Update the subtotal
        this.subtotal = calculatedSubtotal;
        
        // Calculate total amount
        BigDecimal calculatedTotal = subtotal
                .add(tax)
                .add(shippingCost)
                .subtract(discount);
        
        // Update the total amount
        this.totalAmount = calculatedTotal;
        
        return calculatedTotal;
    }

    /**
     * Adds an item to the order and recalculates the total.
     *
     * @param orderItem the item to add to the order
     */
    public void addOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        // Set the order reference in the order item
        orderItem.setOrder(this);
        
        // Add the item to the order
        this.orderItems.add(orderItem);
        
        // Recalculate the total
        calculateTotal();
    }

    /**
     * Updates the status of the order.
     *
     * @param status the new status of the order
     */
    public void updateStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }
        
        // FIXME: Add validation to ensure status transitions are valid
        // For example, an order can't go from CANCELLED to DELIVERED
        
        this.orderStatus = status;
    }

    /**
     * Applies a discount to the order and recalculates the total.
     *
     * @param discountAmount the discount amount to apply
     */
    public void applyDiscount(BigDecimal discountAmount) {
        if (discountAmount == null) {
            throw new IllegalArgumentException("Discount amount cannot be null");
        }
        
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative");
        }
        
        // TODO: Add business logic to validate discount rules
        // For example, discount shouldn't exceed the subtotal
        
        this.discount = discountAmount;
        
        // Recalculate the total
        calculateTotal();
    }

    // Getters and Setters

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
        calculateTotal();
    }

    public ShippingInfo getShippingInfo() {
        return shippingInfo;
    }

    public void setShippingInfo(ShippingInfo shippingInfo) {
        this.shippingInfo = shippingInfo;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
        calculateTotal();
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
        calculateTotal();
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
        calculateTotal();
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(orderId, order.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", user=" + (user != null ? user.getId() : "null") +
                ", orderDate=" + orderDate +
                ", orderStatus=" + orderStatus +
                ", orderItems=" + orderItems.size() +
                ", subtotal=" + subtotal +
                ", tax=" + tax +
                ", shippingCost=" + shippingCost +
                ", discount=" + discount +
                ", totalAmount=" + totalAmount +
                '}';
    }
}