package com.gradlemedium200.core.event;

import com.gradlemedium200.core.model.Order;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Event fired when an order is created in the system.
 * This event contains essential information about the created order
 * and can be used by various components to react to order creation.
 * 
 * @since 1.0
 */
public class OrderCreatedEvent extends DomainEvent {
    
    /**
     * ID of the created order
     */
    private final Long orderId;
    
    /**
     * Number of the created order
     */
    private final String orderNumber;
    
    /**
     * ID of the user who placed the order
     */
    private final Long userId;
    
    /**
     * Total amount of the created order
     */
    private final BigDecimal totalAmount;
    
    /**
     * Creates a new OrderCreatedEvent with the specified order details.
     * 
     * @param order The Order entity that was created
     */
    public OrderCreatedEvent(Order order) {
        this(
            order.getId(),
            order.getOrderNumber(),
            order.getUser().getId(),
            order.getTotalAmount()
        );
    }
    
    /**
     * Creates a new OrderCreatedEvent with the specified details.
     * 
     * @param orderId ID of the created order
     * @param orderNumber Number of the created order
     * @param userId ID of the user who placed the order
     * @param totalAmount Total amount of the created order
     * @throws IllegalArgumentException if total amount is negative
     */
    public OrderCreatedEvent(Long orderId, String orderNumber, Long userId, BigDecimal totalAmount) {
        super(UUID.randomUUID().toString(), System.currentTimeMillis(), "order-service");
        
        this.orderId = Objects.requireNonNull(orderId, "orderId cannot be null");
        this.orderNumber = Objects.requireNonNull(orderNumber, "orderNumber cannot be null");
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.totalAmount = Objects.requireNonNull(totalAmount, "totalAmount cannot be null");
        
        // Validate totalAmount is not negative
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Order total amount cannot be negative");
        }
    }
    
    /**
     * Returns the ID of the created order.
     * 
     * @return The order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Returns the number of the created order.
     * 
     * @return The order number
     */
    public String getOrderNumber() {
        return orderNumber;
    }
    
    /**
     * Returns the ID of the user who placed the order.
     * 
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Returns the total amount of the created order.
     * 
     * @return The order total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "OrderCreatedEvent[" +
                "eventId='" + getEventId() + "', " +
                "timestamp=" + getTimestamp() + ", " +
                "source='" + getSource() + "', " +
                "orderId=" + orderId + ", " +
                "orderNumber='" + orderNumber + "', " +
                "userId=" + userId + ", " +
                "totalAmount=" + totalAmount +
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
        
        OrderCreatedEvent that = (OrderCreatedEvent) o;
        
        if (!orderId.equals(that.orderId)) return false;
        if (!orderNumber.equals(that.orderNumber)) return false;
        if (!userId.equals(that.userId)) return false;
        return totalAmount.equals(that.totalAmount);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + orderId.hashCode();
        result = 31 * result + orderNumber.hashCode();
        result = 31 * result + userId.hashCode();
        result = 31 * result + totalAmount.hashCode();
        return result;
    }
    
    /**
     * Utility method to create an event from an existing order.
     * 
     * @param order The order that was created
     * @return A new OrderCreatedEvent
     */
    public static OrderCreatedEvent fromOrder(Order order) {
        return new OrderCreatedEvent(
            order.getId(),
            order.getOrderNumber(),
            order.getUser().getId(),
            order.getTotalAmount()
        );
    }
    
    /**
     * Checks if this order meets the criteria for high-value order notifications.
     * High-value orders may need special handling or additional security checks.
     *
     * @return true if this is a high-value order
     */
    public boolean isHighValueOrder() {
        // FIXME: Define the threshold for high-value orders based on business requirements
        BigDecimal highValueThreshold = new BigDecimal("1000.00");
        return totalAmount.compareTo(highValueThreshold) >= 0;
    }
    
    // TODO: Add method to convert this event to a notification payload
    // TODO: Consider adding order items information for more detailed event processing
}