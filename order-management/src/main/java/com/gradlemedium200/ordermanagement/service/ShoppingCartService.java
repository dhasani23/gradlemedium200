package com.gradlemedium200.ordermanagement.service;

import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.model.CartItem;

import java.math.BigDecimal;

/**
 * Service interface for shopping cart operations.
 * 
 * This service provides methods for managing shopping carts including:
 * - Creating and retrieving shopping carts
 * - Adding, updating and removing items from carts
 * - Merging anonymous carts with user carts after login
 */
public interface ShoppingCartService {

    /**
     * Creates a new shopping cart for the specified user.
     * If a cart already exists for this user, returns the existing cart.
     *
     * @param userId ID of the user who owns the cart
     * @return The newly created or existing shopping cart
     * @throws IllegalArgumentException if userId is null
     */
    ShoppingCart createCart(Long userId);
    
    /**
     * Retrieves the shopping cart for the specified user.
     * 
     * @param userId ID of the user whose cart to retrieve
     * @return The user's shopping cart or null if no cart exists
     * @throws IllegalArgumentException if userId is null
     */
    ShoppingCart getCartByUserId(Long userId);
    
    /**
     * Retrieves the shopping cart by its ID.
     * 
     * @param cartId ID of the cart to retrieve
     * @return The shopping cart
     * @throws javax.persistence.EntityNotFoundException if cart not found
     */
    ShoppingCart getCartById(Long cartId);
    
    /**
     * Adds an item to the shopping cart with the specified quantity.
     * If the item already exists in the cart, its quantity will be increased.
     * 
     * @param cartId ID of the shopping cart
     * @param productId ID of the product to add
     * @param quantity Quantity to add (must be positive)
     * @return The newly created or updated cart item
     * @throws IllegalArgumentException if any parameters are invalid
     * @throws javax.persistence.EntityNotFoundException if cart or product not found
     */
    CartItem addItemToCart(Long cartId, Long productId, int quantity);
    
    /**
     * Updates the quantity of an item in the shopping cart.
     * If quantity is set to zero or less, the item will be removed from the cart.
     * 
     * @param cartItemId ID of the cart item to update
     * @param quantity New quantity (must be non-negative)
     * @return The updated cart item, or null if item was removed
     * @throws IllegalArgumentException if parameters are invalid
     * @throws javax.persistence.EntityNotFoundException if cart item not found
     */
    CartItem updateCartItemQuantity(Long cartItemId, int quantity);
    
    /**
     * Removes an item from the shopping cart.
     * 
     * @param cartItemId ID of the cart item to remove
     * @throws javax.persistence.EntityNotFoundException if cart item not found
     */
    void removeItemFromCart(Long cartItemId);
    
    /**
     * Removes all items from the shopping cart.
     * 
     * @param cartId ID of the shopping cart to clear
     * @throws javax.persistence.EntityNotFoundException if cart not found
     */
    void clearCart(Long cartId);
    
    /**
     * Merges an anonymous cart with a user's cart after login.
     * Items in the anonymous cart will be added to the user's cart,
     * and the anonymous cart will be deleted.
     * 
     * @param anonymousCartId ID of the anonymous cart
     * @param userId ID of the user
     * @return The merged shopping cart
     * @throws IllegalArgumentException if parameters are invalid
     * @throws javax.persistence.EntityNotFoundException if either cart not found
     */
    ShoppingCart mergeAnonymousCartWithUserCart(Long anonymousCartId, Long userId);
    
    /**
     * Calculates the total price for a shopping cart.
     * 
     * @param cartId ID of the shopping cart
     * @return The total price of all items in the cart
     * @throws javax.persistence.EntityNotFoundException if cart not found
     */
    BigDecimal calculateCartTotal(Long cartId);
}