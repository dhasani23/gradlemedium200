package com.gradlemedium200.ordermanagement.service;

import com.gradlemedium200.ordermanagement.dto.CheckoutRequestDTO;
import com.gradlemedium200.ordermanagement.dto.CheckoutSummaryDTO;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;

import java.math.BigDecimal;

/**
 * Service interface for checkout operations.
 * This interface defines methods for processing checkout requests and calculating checkout costs.
 */
public interface CheckoutService {

    /**
     * Processes a checkout request to create an order.
     * This method handles the entire checkout flow including:
     * - Cart validation
     * - Cost calculation
     * - Order creation
     * - Payment processing
     * - Cart clearing
     *
     * @param checkoutRequest the checkout request containing cart ID, shipping info, and payment details
     * @return the created order
     * @throws IllegalArgumentException if the checkout request is invalid
     */
    Order processCheckout(CheckoutRequestDTO checkoutRequest);
    
    /**
     * Calculates a checkout summary with all costs for a cart.
     * This method calculates:
     * - Subtotal from cart items
     * - Shipping costs based on selected method
     * - Tax amount
     * - Discount amount (if applicable)
     * - Total amount
     *
     * @param cartId the ID of the shopping cart
     * @param shippingMethod the selected shipping method
     * @param discountCode optional discount code to apply (can be null)
     * @return a checkout summary with all calculated costs
     * @throws IllegalArgumentException if the cart ID or shipping method is invalid
     */
    CheckoutSummaryDTO calculateCheckoutSummary(Long cartId, ShippingMethod shippingMethod, String discountCode);
}