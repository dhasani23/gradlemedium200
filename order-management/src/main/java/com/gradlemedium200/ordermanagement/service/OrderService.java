package com.gradlemedium200.ordermanagement.service;

import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.OrderItem;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Service interface for order-related operations.
 * This interface defines the contract for managing orders within the application.
 */
public interface OrderService {

    /**
     * Creates a new order for a user based on their shopping cart.
     *
     * @param userId The ID of the user placing the order
     * @param shoppingCartId The ID of the shopping cart to convert to an order
     * @return The newly created Order
     * @throws IllegalArgumentException if the shopping cart is empty or invalid
     */
    Order createOrder(Long userId, Long shoppingCartId);
    
    /**
     * Creates an order from a shopping cart with additional information.
     *
     * @param cart The shopping cart to convert to an order
     * @param userId The ID of the user placing the order
     * @param shippingMethod The shipping method to use for the order
     * @param costs Map of cost components (e.g., subtotal, shipping, tax)
     * @return The newly created Order
     */
    Order createOrderFromCart(ShoppingCart cart, Long userId, ShippingMethod shippingMethod, Map<String, BigDecimal> costs);

    /**
     * Retrieves an order by its unique identifier.
     *
     * @param orderId The unique identifier of the order to retrieve
     * @return The requested Order if found
     * @throws OrderNotFoundException if no order exists with the given ID
     */
    Order getOrderById(String orderId);
    
    /**
     * Retrieves an order by its unique identifier (Long version).
     *
     * @param orderId The unique identifier of the order to retrieve
     * @return The requested Order if found
     * @throws OrderNotFoundException if no order exists with the given ID
     */
    Order getOrderById(Long orderId);

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user whose orders are to be retrieved
     * @return A list of orders associated with the user
     */
    List<Order> getOrdersByUserId(Long userId);

    /**
     * Updates the status of an order.
     *
     * @param orderId The ID of the order to update
     * @param status The new status to set for the order
     * @return The updated Order
     * @throws OrderNotFoundException if no order exists with the given ID
     * @throws IllegalStateException if the status transition is not allowed
     */
    Order updateOrderStatus(String orderId, OrderStatus status);

    /**
     * Cancels an existing order.
     * 
     * @param orderId The ID of the order to cancel
     * @return The canceled Order with updated status
     * @throws OrderNotFoundException if no order exists with the given ID
     * @throws IllegalStateException if the order cannot be canceled due to its current status
     */
    Order cancelOrder(String orderId);

    /**
     * Adds a new item to an existing order.
     *
     * @param orderId The ID of the order to modify
     * @param productId The ID of the product to add
     * @param quantity The quantity of the product to add
     * @return The newly added OrderItem
     * @throws OrderNotFoundException if no order exists with the given ID
     * @throws ProductNotFoundException if no product exists with the given ID
     * @throws IllegalStateException if the order is in a state where items can't be added
     */
    OrderItem addItemToOrder(String orderId, Long productId, int quantity);

    /**
     * Removes an item from an existing order.
     *
     * @param orderId The ID of the order to modify
     * @param orderItemId The ID of the order item to remove
     * @throws OrderNotFoundException if no order exists with the given ID
     * @throws OrderItemNotFoundException if no order item exists with the given ID
     * @throws IllegalStateException if the order is in a state where items can't be removed
     */
    void removeItemFromOrder(String orderId, Long orderItemId);

    /**
     * Calculates the total amount for an order.
     * This includes the sum of all order items plus applicable taxes and shipping costs.
     *
     * @param orderId The ID of the order to calculate the total for
     * @return The calculated total amount for the order
     * @throws OrderNotFoundException if no order exists with the given ID
     */
    BigDecimal calculateOrderTotal(String orderId);
}