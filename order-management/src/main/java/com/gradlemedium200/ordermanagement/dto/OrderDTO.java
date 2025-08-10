package com.gradlemedium200.ordermanagement.dto;

import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Transfer Object representing an order with all its details for API responses and requests.
 * This DTO is used to transfer order information between different layers of the application and
 * expose it to the API clients without revealing the internal domain model.
 */
public class OrderDTO {
    
    private String orderId;
    private Long userId;
    private LocalDateTime orderDate;
    private OrderStatus orderStatus;
    private List<OrderItemDTO> orderItems;
    private ShippingInfoDTO shippingInfo;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal shippingCost;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    
    /**
     * Default constructor.
     */
    public OrderDTO() {
        this.orderItems = new ArrayList<>();
    }
    
    /**
     * Constructor with all required fields.
     *
     * @param orderId       Unique identifier for the order
     * @param userId        ID of the user who placed the order
     * @param orderDate     Date and time when the order was placed
     * @param orderStatus   Current status of the order
     * @param orderItems    List of items included in the order
     * @param shippingInfo  Shipping information for the order
     * @param subtotal      Subtotal of all items before tax and shipping
     * @param tax           Tax amount applied to the order
     * @param shippingCost  Cost of shipping for the order
     * @param discount      Discount amount applied to the order
     * @param totalAmount   Total amount of the order including all costs and discounts
     */
    public OrderDTO(String orderId, Long userId, LocalDateTime orderDate, OrderStatus orderStatus,
                   List<OrderItemDTO> orderItems, ShippingInfoDTO shippingInfo, BigDecimal subtotal,
                   BigDecimal tax, BigDecimal shippingCost, BigDecimal discount, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        this.shippingInfo = shippingInfo;
        this.subtotal = subtotal;
        this.tax = tax;
        this.shippingCost = shippingCost;
        this.discount = discount;
        this.totalAmount = totalAmount;
    }
    
    /**
     * Calculate total price based on subtotal, tax, shipping cost, and discounts.
     * This is a convenience method for clients to recalculate the total if needed.
     *
     * @return The calculated total amount
     */
    public BigDecimal calculateTotal() {
        BigDecimal total = subtotal != null ? subtotal : BigDecimal.ZERO;
        
        if (tax != null) {
            total = total.add(tax);
        }
        
        if (shippingCost != null) {
            total = total.add(shippingCost);
        }
        
        if (discount != null) {
            total = total.subtract(discount);
        }
        
        return total;
    }
    
    /**
     * Verifies if the total amount matches the calculated total.
     *
     * @return true if the total amount matches the calculated total, false otherwise
     */
    public boolean isValidTotal() {
        BigDecimal calculated = calculateTotal();
        return totalAmount != null && calculated.compareTo(totalAmount) == 0;
    }
    
    /**
     * Gets the total number of items in the order.
     *
     * @return The total quantity of items
     */
    public int getTotalItemCount() {
        return orderItems.stream()
                .mapToInt(OrderItemDTO::getQuantity)
                .sum();
    }
    
    // Getters and setters
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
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
    
    public List<OrderItemDTO> getOrderItems() {
        return orderItems;
    }
    
    public void setOrderItems(List<OrderItemDTO> orderItems) {
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
    }
    
    /**
     * Add an item to the order.
     *
     * @param orderItem The item to add
     */
    public void addOrderItem(OrderItemDTO orderItem) {
        if (orderItems == null) {
            orderItems = new ArrayList<>();
        }
        orderItems.add(orderItem);
        
        // TODO: Recalculate totals when item is added
    }
    
    public ShippingInfoDTO getShippingInfo() {
        return shippingInfo;
    }
    
    public void setShippingInfo(ShippingInfoDTO shippingInfo) {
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
    }
    
    public BigDecimal getShippingCost() {
        return shippingCost;
    }
    
    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }
    
    public BigDecimal getDiscount() {
        return discount;
    }
    
    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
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
        OrderDTO orderDTO = (OrderDTO) o;
        return Objects.equals(orderId, orderDTO.orderId) &&
                Objects.equals(userId, orderDTO.userId) &&
                Objects.equals(orderDate, orderDTO.orderDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderId, userId, orderDate);
    }
    
    @Override
    public String toString() {
        return "OrderDTO{" +
                "orderId='" + orderId + '\'' +
                ", userId=" + userId +
                ", orderDate=" + orderDate +
                ", orderStatus=" + orderStatus +
                ", orderItems.size=" + (orderItems != null ? orderItems.size() : 0) +
                ", subtotal=" + subtotal +
                ", totalAmount=" + totalAmount +
                '}';
    }
}