package com.gradlemedium200.core.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * Data transfer object for Order entity.
 * This class is used to transfer order data between different layers of the application.
 */
public class OrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String orderNumber;
    private UserDTO user;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private String status;
    private List<OrderItemDTO> items;
    private String shippingAddress;
    private String billingAddress;
    
    /**
     * Default constructor.
     */
    public OrderDTO() {
        this.items = new ArrayList<>();
    }
    
    /**
     * Constructor with all fields.
     * 
     * @param id Order ID
     * @param orderNumber Unique order number
     * @param user User who placed the order
     * @param orderDate Date when the order was placed
     * @param totalAmount Total amount of the order
     * @param status Current status of the order
     * @param items Items included in the order
     * @param shippingAddress Shipping address for the order
     * @param billingAddress Billing address for the order
     */
    public OrderDTO(Long id, String orderNumber, UserDTO user, LocalDateTime orderDate, 
                   BigDecimal totalAmount, String status, List<OrderItemDTO> items,
                   String shippingAddress, String billingAddress) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.user = user;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.items = items != null ? items : new ArrayList<>();
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
    }
    
    /**
     * Returns the total number of items in the order.
     * 
     * @return The total number of items across all order items
     */
    public int getItemCount() {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        for (OrderItemDTO item : items) {
            // FIXME: Handle null quantities properly
            if (item != null) {
                // Assuming OrderItemDTO has a getQuantity method
                count += item.getQuantity();
            }
        }
        return count;
    }

    // Getters and Setters
    
    /**
     * Get the order ID.
     * 
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the order ID.
     * 
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the unique order number.
     * 
     * @return the orderNumber
     */
    public String getOrderNumber() {
        return orderNumber;
    }

    /**
     * Set the unique order number.
     * 
     * @param orderNumber the orderNumber to set
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    /**
     * Get the user who placed the order.
     * 
     * @return the user
     */
    public UserDTO getUser() {
        return user;
    }

    /**
     * Set the user who placed the order.
     * 
     * @param user the user to set
     */
    public void setUser(UserDTO user) {
        this.user = user;
    }

    /**
     * Get the date when the order was placed.
     * 
     * @return the orderDate
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    /**
     * Set the date when the order was placed.
     * 
     * @param orderDate the orderDate to set
     */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    /**
     * Get the total amount of the order.
     * 
     * @return the totalAmount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Set the total amount of the order.
     * 
     * @param totalAmount the totalAmount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Get the current status of the order.
     * 
     * @return the status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Set the current status of the order.
     * 
     * @param status the status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Get the items included in the order.
     * 
     * @return the items
     */
    public List<OrderItemDTO> getItems() {
        return items;
    }

    /**
     * Set the items included in the order.
     * 
     * @param items the items to set
     */
    public void setItems(List<OrderItemDTO> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    /**
     * Get the shipping address for the order.
     * 
     * @return the shippingAddress
     */
    public String getShippingAddress() {
        return shippingAddress;
    }

    /**
     * Set the shipping address for the order.
     * 
     * @param shippingAddress the shippingAddress to set
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    /**
     * Get the billing address for the order.
     * 
     * @return the billingAddress
     */
    public String getBillingAddress() {
        return billingAddress;
    }

    /**
     * Set the billing address for the order.
     * 
     * @param billingAddress the billingAddress to set
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    @Override
    public String toString() {
        return "OrderDTO{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", user=" + (user != null ? user.getId() : null) +
                ", orderDate=" + orderDate +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", items=" + (items != null ? items.size() : 0) +
                ", shippingAddress='" + shippingAddress + '\'' +
                ", billingAddress='" + billingAddress + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        OrderDTO orderDTO = (OrderDTO) o;
        
        if (id != null ? !id.equals(orderDTO.id) : orderDTO.id != null) return false;
        return orderNumber != null ? orderNumber.equals(orderDTO.orderNumber) : orderDTO.orderNumber == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (orderNumber != null ? orderNumber.hashCode() : 0);
        return result;
    }
}