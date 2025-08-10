package com.gradlemedium200.ordermanagement.repository;

import com.gradlemedium200.ordermanagement.model.CartItem;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ShoppingCart entity operations.
 */
@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {

    /**
     * Find a shopping cart by user ID.
     *
     * @param userId the user ID
     * @return an Optional containing the shopping cart if found
     */
    Optional<ShoppingCart> findByUserId(Long userId);
    
    /**
     * Find a shopping cart by user ID.
     * This is an alias for findByUserId for compatibility.
     *
     * @param userId the user ID
     * @return an Optional containing the shopping cart if found
     */
    default Optional<ShoppingCart> findByUser_Id(Long userId) {
        return findByUserId(userId);
    }
    
    /**
     * Find abandoned shopping carts.
     * Abandoned carts are those that have not been updated for a specified time.
     *
     * @param lastUpdatedBefore the cutoff date for considering a cart abandoned
     * @return a list of abandoned shopping carts
     */
    List<ShoppingCart> findByUpdatedAtBefore(LocalDateTime lastUpdatedBefore);
    
    /**
     * Find shopping carts by their status.
     *
     * @param active the active status
     * @return a list of shopping carts with the given active status
     */
    List<ShoppingCart> findByActive(boolean active);
    
    /**
     * Count the number of active shopping carts.
     *
     * @return the count of active shopping carts
     */
    long countByActiveTrue();
    
    /**
     * Calculate the total amount for a shopping cart from its items.
     *
     * @param cartId the shopping cart ID
     * @return the total amount for the shopping cart
     */
    @Query("SELECT SUM(ci.totalPrice) FROM CartItem ci WHERE ci.shoppingCart.id = :cartId")
    Double calculateCartTotal(@Param("cartId") Long cartId);
    
    /**
     * Find shopping carts that have a specific product.
     *
     * @param productId the product ID
     * @return a list of shopping carts containing the product
     */
    @Query("SELECT DISTINCT sc FROM ShoppingCart sc JOIN sc.cartItems ci WHERE ci.product.id = :productId")
    List<ShoppingCart> findByProductId(@Param("productId") Long productId);
    
    /**
     * Find a cart item by ID.
     *
     * @param cartItemId the cart item ID
     * @return the cart item if found
     */
    @Query("SELECT ci FROM CartItem ci WHERE ci.id = :cartItemId")
    Optional<CartItem> findCartItemById(@Param("cartItemId") Long cartItemId);
}