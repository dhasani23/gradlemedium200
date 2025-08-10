package com.gradlemedium200.ordermanagement.model;

import com.gradlemedium200.core.model.BaseEntity;
import com.gradlemedium200.productcatalog.model.Product;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing an individual item in a shopping cart with quantity.
 * This class keeps track of product, quantity, and calculates the total price
 * based on the quantity and product price.
 */
@Entity
@Table(name = "cart_items")
public class CartItem extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shopping_cart_id", nullable = false)
    private ShoppingCart shoppingCart;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id")
    private Product product;
    
    @Column(name = "product_id", insertable = false, updatable = false)
    private Long productId;
    
    @Column(name = "product_name")
    private String productName;
    
    @Column(nullable = false)
    private int quantity;
    
    @Column(name = "unit_price")
    private BigDecimal price;
    
    @Column(name = "added_date")
    private LocalDateTime addedDate;
    
    @Column(name = "total_price")
    private BigDecimal totalPrice;
    
    /**
     * Default constructor
     */
    public CartItem() {
        this.addedDate = LocalDateTime.now();
        this.quantity = 0;
        this.totalPrice = BigDecimal.ZERO;
    }
    
    /**
     * Constructor with product and quantity
     * 
     * @param product The product to add to cart
     * @param quantity Initial quantity
     */
    public CartItem(Product product, int quantity) {
        this();
        this.product = product;
        this.productId = product != null ? product.getId() : null;
        this.productName = product != null ? product.getName() : null;
        this.price = product != null ? product.getPrice() : BigDecimal.ZERO;
        this.quantity = quantity;
        calculateTotalPrice();
    }
    
    /**
     * Complete constructor
     * 
     * @param shoppingCart The shopping cart this item belongs to
     * @param product The product to add to cart
     * @param quantity Initial quantity
     */
    public CartItem(ShoppingCart shoppingCart, Product product, int quantity) {
        this(product, quantity);
        this.shoppingCart = shoppingCart;
    }
    
    /**
     * Increases the quantity of this item by the specified amount.
     * Will recalculate the total price after quantity change.
     * 
     * @param amount Amount to increase quantity by
     */
    public void incrementQuantity(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot increment by negative amount");
        }
        
        this.quantity += amount;
        calculateTotalPrice();
        
        // FIXME: Add notification to shopping cart that total should be recalculated
    }
    
    /**
     * Decreases the quantity of this item by the specified amount.
     * Will recalculate the total price after quantity change.
     * 
     * @param amount Amount to decrease quantity by
     * @throws IllegalArgumentException if the amount is greater than current quantity
     */
    public void decrementQuantity(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cannot decrement by negative amount");
        }
        
        if (amount > this.quantity) {
            throw new IllegalArgumentException("Cannot decrease quantity below zero");
        }
        
        this.quantity -= amount;
        calculateTotalPrice();
        
        // TODO: Consider adding method to remove item if quantity reaches zero
        // TODO: Add notification to shopping cart that total should be recalculated
    }
    
    /**
     * Calculates the total price for this cart item based on 
     * quantity and product price.
     * 
     * @return The calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        BigDecimal unitPrice = null;
        
        if (product != null && product.getPrice() != null) {
            unitPrice = product.getPrice();
        } else if (price != null) {
            unitPrice = price;
        } else {
            unitPrice = BigDecimal.ZERO;
        }
        
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return this.totalPrice;
    }
    
    // Getters and Setters
    
    @Override
    public Long getId() {
        return id;
    }
    
    @Override
    public void setId(Long id) {
        this.id = id;
    }
    
    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }
    
    public void setShoppingCart(ShoppingCart shoppingCart) {
        this.shoppingCart = shoppingCart;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
            this.productName = product.getName();
            this.price = product.getPrice();
        }
        // Recalculate total price when product changes
        calculateTotalPrice();
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
        calculateTotalPrice();
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
        calculateTotalPrice();
    }
    
    public LocalDateTime getAddedDate() {
        return addedDate;
    }
    
    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return quantity == cartItem.quantity &&
               Objects.equals(id, cartItem.id) &&
               Objects.equals(productId, cartItem.productId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, productId, quantity);
    }
    
    @Override
    public String toString() {
        return "CartItem{" +
               "id=" + id +
               ", productId=" + productId +
               ", productName='" + productName + '\'' +
               ", quantity=" + quantity +
               ", price=" + price +
               ", totalPrice=" + totalPrice +
               '}';
    }
}