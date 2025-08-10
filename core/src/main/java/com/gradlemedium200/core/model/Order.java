package com.gradlemedium200.core.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Core domain entity representing an order in the system.
 * This class extends BaseEntity and contains all information related to a customer order
 * including order details, items, and addresses.
 */
public class Order extends BaseEntity {
    
    private String orderNumber;
    private User user;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private String status;
    private List<OrderItem> items;
    private String shippingAddress;
    private String billingAddress;
    
    /**
     * Default constructor
     */
    public Order() {
        this.items = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO;
        this.status = "NEW";
    }
    
    /**
     * Constructor with basic order information
     * 
     * @param orderNumber The unique order number
     * @param user The user who placed the order
     */
    public Order(String orderNumber, User user) {
        this();
        this.orderNumber = orderNumber;
        this.user = user;
    }
    
    /**
     * Constructor with all fields
     * 
     * @param orderNumber The unique order number
     * @param user The user who placed the order
     * @param orderDate The date when the order was placed
     * @param totalAmount The total amount of the order
     * @param status The current status of the order
     * @param shippingAddress The shipping address for the order
     * @param billingAddress The billing address for the order
     */
    public Order(String orderNumber, User user, LocalDateTime orderDate, 
            BigDecimal totalAmount, String status, String shippingAddress, String billingAddress) {
        this(orderNumber, user);
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
    }
    
    /**
     * Adds a product to the order with the specified quantity.
     * Creates a new OrderItem and adds it to the items list.
     * 
     * @param product The product to add
     * @param quantity The quantity of the product to add
     */
    public void addItem(Product product, int quantity) {
        // Validate inputs
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Check if the product is already in the order
        for (OrderItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                // Product already exists, update quantity instead
                item.setQuantity(item.getQuantity() + quantity);
                // Recalculate total
                this.totalAmount = calculateTotal();
                return;
            }
        }
        
        // Product not in order, create new OrderItem
        OrderItem newItem = new OrderItem();
        newItem.setProduct(product);
        newItem.setQuantity(quantity);
        newItem.setPrice(product.getPrice());
        
        // Add to items list
        items.add(newItem);
        
        // Recalculate total
        this.totalAmount = calculateTotal();
    }
    
    /**
     * Removes an item from the order.
     * 
     * @param orderItem The OrderItem to remove
     */
    public void removeItem(OrderItem orderItem) {
        if (orderItem == null) {
            throw new IllegalArgumentException("OrderItem cannot be null");
        }
        
        if (items.remove(orderItem)) {
            // Recalculate total if item was successfully removed
            this.totalAmount = calculateTotal();
        }
    }
    
    /**
     * Calculates the total amount of the order based on all items.
     * 
     * @return The calculated total amount
     */
    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        
        for (OrderItem item : items) {
            // Multiply price by quantity for each item
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemTotal);
        }
        
        // TODO: Apply any discounts, taxes or shipping costs
        
        return total;
    }
    
    /**
     * Updates the status of the order.
     * 
     * @param newStatus The new status for the order
     */
    public void updateStatus(String newStatus) {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        
        // TODO: Add validation for valid status transitions
        
        this.status = newStatus;
    }
    
    /**
     * Returns the total number of items in the order.
     * This counts the sum of quantities across all order items.
     * 
     * @return The total item count
     */
    public int getItemCount() {
        int count = 0;
        
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        
        return count;
    }
    
    /**
     * Inner class representing an order item.
     * Contains information about a product in the order, including quantity and price.
     */
    public static class OrderItem {
        private Product product;
        private int quantity;
        private BigDecimal price; // Price at time of order, may differ from current product price
        
        public OrderItem() {
            this.quantity = 0;
            this.price = BigDecimal.ZERO;
        }
        
        public OrderItem(Product product, int quantity, BigDecimal price) {
            this.product = product;
            this.quantity = quantity;
            this.price = price;
        }
        
        // Getters and Setters
        public Product getProduct() {
            return product;
        }
        
        public void setProduct(Product product) {
            this.product = product;
        }
        
        public int getQuantity() {
            return quantity;
        }
        
        public void setQuantity(int quantity) {
            if (quantity < 0) {
                throw new IllegalArgumentException("Quantity cannot be negative");
            }
            this.quantity = quantity;
        }
        
        public BigDecimal getPrice() {
            return price;
        }
        
        public void setPrice(BigDecimal price) {
            if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Price cannot be null or negative");
            }
            this.price = price;
        }
        
        /**
         * Calculates the total price for this item (price * quantity)
         * 
         * @return The total price for this item
         */
        public BigDecimal getTotalPrice() {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            OrderItem orderItem = (OrderItem) o;
            return quantity == orderItem.quantity &&
                   Objects.equals(product, orderItem.product) &&
                   Objects.equals(price, orderItem.price);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(product, quantity, price);
        }
    }
    
    // Getters and Setters
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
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
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        // Recalculate total when items are set
        this.totalAmount = calculateTotal();
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public String getBillingAddress() {
        return billingAddress;
    }
    
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Order order = (Order) o;
        return Objects.equals(orderNumber, order.orderNumber) &&
               Objects.equals(user, order.user) &&
               Objects.equals(orderDate, order.orderDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderNumber, user, orderDate);
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + getId() +
                ", orderNumber='" + orderNumber + '\'' +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", orderDate=" + orderDate +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                ", itemCount=" + getItemCount() +
                '}';
    }
}