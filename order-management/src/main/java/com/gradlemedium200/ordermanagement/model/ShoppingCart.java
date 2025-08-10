package com.gradlemedium200.ordermanagement.model;

import com.gradlemedium200.core.model.BaseEntity;
import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.usermanagement.model.User;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Entity representing a customer's shopping cart containing items to be purchased.
 * A shopping cart is associated with a specific user and maintains a list of cart items,
 * along with summary information like total amount and item count.
 */
@Entity
@Table(name = "shopping_carts")
public class ShoppingCart extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @OneToMany(mappedBy = "shoppingCart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> cartItems = new ArrayList<>();

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "total_items")
    private int totalItems;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Default constructor for JPA
     */
    public ShoppingCart() {
        this.totalItems = 0;
        this.totalAmount = BigDecimal.ZERO;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Constructor with user parameter
     * 
     * @param user The user who owns this shopping cart
     */
    public ShoppingCart(User user) {
        this();
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }
    
    /**
     * Constructor with userId parameter
     * 
     * @param userId The ID of the user who owns this shopping cart
     */
    public ShoppingCart(Long userId) {
        this();
        this.userId = userId;
    }

    /**
     * Adds a product to the cart with the specified quantity.
     * If the product is already in the cart, its quantity will be increased.
     * 
     * @param product  The product to add to the cart
     * @param quantity The quantity of the product to add
     * @return The cart item that was added or updated
     */
    public CartItem addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Check if the product is already in the cart
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct() != null && item.getProduct().getId().equals(product.getId()))
                .findFirst();
        
        CartItem cartItem;
        if (existingItem.isPresent()) {
            // Update existing item quantity
            cartItem = existingItem.get();
            cartItem.incrementQuantity(quantity);
            cartItem.calculateTotalPrice();
        } else {
            // Create a new cart item
            cartItem = new CartItem(this, product, quantity);
            cartItems.add(cartItem);
        }
        
        // Update the cart
        calculateTotals();
        updateLastUpdated();
        
        return cartItem;
    }

    /**
     * Removes an item from the cart.
     * 
     * @param cartItem The cart item to remove
     * @return true if the item was removed, false otherwise
     */
    public boolean removeItem(CartItem cartItem) {
        if (cartItem == null) {
            throw new IllegalArgumentException("Cart item cannot be null");
        }
        
        boolean removed = cartItems.remove(cartItem);
        if (removed) {
            calculateTotals();
            updateLastUpdated();
        }
        
        return removed;
    }
    
    /**
     * Removes an item from the cart by its ID.
     * 
     * @param cartItemId The ID of the cart item to remove
     * @return true if the item was removed, false otherwise
     */
    public boolean removeItemById(Long cartItemId) {
        if (cartItemId == null) {
            throw new IllegalArgumentException("Cart item ID cannot be null");
        }
        
        boolean removed = cartItems.removeIf(item -> item.getId().equals(cartItemId));
        if (removed) {
            calculateTotals();
            updateLastUpdated();
        }
        
        return removed;
    }

    /**
     * Updates the quantity of an item in the cart.
     * If the quantity is set to zero or less, the item will be removed from the cart.
     * 
     * @param cartItem The cart item to update
     * @param quantity The new quantity
     * @return The updated cart item or null if the item was removed
     */
    public CartItem updateItemQuantity(CartItem cartItem, int quantity) {
        if (cartItem == null) {
            throw new IllegalArgumentException("Cart item cannot be null");
        }
        
        if (quantity <= 0) {
            // Remove the item if quantity is zero or negative
            removeItem(cartItem);
            return null;
        }
        
        // Find the cart item in the list
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getId().equals(cartItem.getId()))
                .findFirst();
                
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(quantity);
            item.calculateTotalPrice();
            
            calculateTotals();
            updateLastUpdated();
            
            return item;
        } else {
            throw new IllegalArgumentException("Cart item not found in this cart");
        }
    }
    
    /**
     * Updates the quantity of an item in the cart by its ID.
     * If the quantity is set to zero or less, the item will be removed from the cart.
     * 
     * @param cartItemId The ID of the cart item to update
     * @param quantity The new quantity
     * @return The updated cart item or null if the item was removed or not found
     */
    public CartItem updateItemQuantityById(Long cartItemId, int quantity) {
        if (cartItemId == null) {
            throw new IllegalArgumentException("Cart item ID cannot be null");
        }
        
        if (quantity <= 0) {
            // Remove the item if quantity is zero or negative
            boolean removed = removeItemById(cartItemId);
            return null;
        }
        
        // Find the cart item in the list
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst();
                
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(quantity);
            item.calculateTotalPrice();
            
            calculateTotals();
            updateLastUpdated();
            
            return item;
        }
        
        return null;
    }

    /**
     * Removes all items from the cart.
     */
    public void clearCart() {
        cartItems.clear();
        totalItems = 0;
        totalAmount = BigDecimal.ZERO;
        updateLastUpdated();
    }

    /**
     * Recalculates the total items and amount in the cart.
     * This should be called after any operation that changes the cart contents.
     */
    public void calculateTotals() {
        totalItems = cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
                
        totalAmount = cartItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Updates the last updated timestamp to the current time.
     */
    private void updateLastUpdated() {
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Checks if the cart is empty
     * 
     * @return true if the cart has no items, false otherwise
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
    
    /**
     * Gets the cart item by product ID
     * 
     * @param productId The product ID to find
     * @return The cart item if found, null otherwise
     */
    public CartItem getCartItemByProductId(Long productId) {
        if (productId == null) {
            return null;
        }
        
        return cartItems.stream()
                .filter(item -> item.getProduct() != null && item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    // Getters and Setters

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }
    
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems != null ? cartItems : new ArrayList<>();
        calculateTotals();
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    @Override
    public String toString() {
        return "ShoppingCart{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", totalItems=" + totalItems +
                ", totalAmount=" + totalAmount +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}