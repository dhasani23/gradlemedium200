package com.gradlemedium200.ordermanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data Transfer Object representing a shopping cart for API responses and requests.
 * Contains information about a user's shopping cart including all items, counts,
 * and total amounts.
 */
public class ShoppingCartDTO {
    private Long id;
    private Long userId;
    private List<CartItemDTO> cartItems;
    private LocalDateTime lastUpdated;
    private int totalItems;
    private BigDecimal totalAmount;

    /**
     * Default constructor
     */
    public ShoppingCartDTO() {
        this.cartItems = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
        this.totalItems = 0;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Parameterized constructor to create a shopping cart with all required fields
     * 
     * @param id The ID of the shopping cart
     * @param userId The ID of the user who owns the cart
     * @param cartItems The list of items in the cart
     * @param lastUpdated When the cart was last updated
     */
    public ShoppingCartDTO(Long id, Long userId, List<CartItemDTO> cartItems, LocalDateTime lastUpdated) {
        this.id = id;
        this.userId = userId;
        this.cartItems = cartItems != null ? cartItems : new ArrayList<>();
        this.lastUpdated = lastUpdated != null ? lastUpdated : LocalDateTime.now();
        this.calculateTotals();
    }

    /**
     * Calculates the total items and amount in the cart
     */
    public void calculateTotals() {
        // Reset totals
        this.totalItems = 0;
        this.totalAmount = BigDecimal.ZERO;
        
        // Calculate totals based on cart items
        if (cartItems != null && !cartItems.isEmpty()) {
            for (CartItemDTO item : cartItems) {
                this.totalItems += item.getQuantity();
                if (item.getTotalPrice() != null) {
                    this.totalAmount = this.totalAmount.add(item.getTotalPrice());
                }
            }
        }
    }

    /**
     * Updates the last updated timestamp to the current time
     */
    public void updateTimestamp() {
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Adds a cart item to the shopping cart
     * 
     * @param cartItem The cart item to add
     */
    public void addCartItem(CartItemDTO cartItem) {
        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }
        
        // Check if the product is already in the cart
        boolean itemExists = false;
        for (CartItemDTO existingItem : cartItems) {
            if (Objects.equals(existingItem.getProductId(), cartItem.getProductId())) {
                // Update existing item's quantity instead of adding a new one
                int newQuantity = existingItem.getQuantity() + cartItem.getQuantity();
                existingItem.setQuantity(newQuantity);
                itemExists = true;
                break;
            }
        }
        
        // If the item doesn't exist, add it to the cart
        if (!itemExists) {
            cartItems.add(cartItem);
        }
        
        // Recalculate totals and update timestamp
        calculateTotals();
        updateTimestamp();
    }

    /**
     * Removes a cart item from the shopping cart
     * 
     * @param cartItemId The ID of the cart item to remove
     * @return true if item was removed, false if not found
     */
    public boolean removeCartItem(Long cartItemId) {
        boolean removed = false;
        
        if (cartItems != null) {
            removed = cartItems.removeIf(item -> Objects.equals(item.getId(), cartItemId));
            
            if (removed) {
                // Recalculate totals and update timestamp
                calculateTotals();
                updateTimestamp();
            }
        }
        
        return removed;
    }

    // Getters and setters

    /**
     * Get the shopping cart ID
     * 
     * @return The shopping cart ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the shopping cart ID
     * 
     * @param id The shopping cart ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the user ID
     * 
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Set the user ID
     * 
     * @param userId The user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Get the list of cart items
     * 
     * @return The list of cart items
     */
    public List<CartItemDTO> getCartItems() {
        return cartItems;
    }

    /**
     * Set the list of cart items and recalculate totals
     * 
     * @param cartItems The list of cart items
     */
    public void setCartItems(List<CartItemDTO> cartItems) {
        this.cartItems = cartItems;
        calculateTotals();
    }

    /**
     * Get the last updated timestamp
     * 
     * @return The last updated timestamp
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Set the last updated timestamp
     * 
     * @param lastUpdated The last updated timestamp
     */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Get the total items count
     * 
     * @return The total items count
     */
    public int getTotalItems() {
        return totalItems;
    }

    /**
     * Set the total items count
     * 
     * @param totalItems The total items count
     */
    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    /**
     * Get the total amount
     * 
     * @return The total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * Set the total amount
     * 
     * @param totalAmount The total amount
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Checks if the shopping cart is empty
     * 
     * @return true if the cart has no items, false otherwise
     */
    public boolean isEmpty() {
        return cartItems == null || cartItems.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShoppingCartDTO that = (ShoppingCartDTO) o;
        return totalItems == that.totalItems &&
                Objects.equals(id, that.id) &&
                Objects.equals(userId, that.userId) &&
                Objects.equals(cartItems, that.cartItems) &&
                Objects.equals(lastUpdated, that.lastUpdated) &&
                Objects.equals(totalAmount, that.totalAmount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, cartItems, lastUpdated, totalItems, totalAmount);
    }

    @Override
    public String toString() {
        return "ShoppingCartDTO{" +
                "id=" + id +
                ", userId=" + userId +
                ", cartItems=" + cartItems +
                ", lastUpdated=" + lastUpdated +
                ", totalItems=" + totalItems +
                ", totalAmount=" + totalAmount +
                '}';
    }
}