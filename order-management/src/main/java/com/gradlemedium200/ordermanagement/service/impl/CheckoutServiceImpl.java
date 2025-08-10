package com.gradlemedium200.ordermanagement.service.impl;

import com.gradlemedium200.ordermanagement.dto.CheckoutRequestDTO;
import com.gradlemedium200.ordermanagement.dto.CheckoutSummaryDTO;
import com.gradlemedium200.ordermanagement.dto.ShippingInfoDTO;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.ShippingInfo;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import com.gradlemedium200.ordermanagement.service.CheckoutService;
import com.gradlemedium200.ordermanagement.service.DiscountService;
import com.gradlemedium200.ordermanagement.service.OrderService;
import com.gradlemedium200.ordermanagement.service.ShippingService;
import com.gradlemedium200.ordermanagement.service.ShoppingCartService;
import com.gradlemedium200.usermanagement.model.User;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of the CheckoutService interface that handles order checkout operations.
 * This service manages the checkout flow including cart validation, shipping calculations,
 * discounts application, tax calculation, and order creation.
 */
@Service
public class CheckoutServiceImpl implements CheckoutService {

    private static final Logger logger = LoggerFactory.getLogger(CheckoutServiceImpl.class);
    
    // Tax rate (simplified as a constant for now)
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08"); // 8%
    
    private final OrderService orderService;
    private final ShoppingCartService shoppingCartService;
    private final ShippingService shippingService;
    private final DiscountService discountService;
    
    /**
     * Constructor for dependency injection.
     *
     * @param orderService Service for order operations
     * @param shoppingCartService Service for shopping cart operations
     * @param shippingService Service for shipping calculations and operations
     * @param discountService Service for discount validations and calculations
     */
    @Autowired
    public CheckoutServiceImpl(
            OrderService orderService,
            ShoppingCartService shoppingCartService,
            ShippingService shippingService,
            DiscountService discountService) {
        this.orderService = orderService;
        this.shoppingCartService = shoppingCartService;
        this.shippingService = shippingService;
        this.discountService = discountService;
    }
    
    /**
     * Processes a checkout request to create an order.
     *
     * @param checkoutRequest the checkout request containing cart ID, shipping info, and payment details
     * @return the created order
     */
    @Override
    @Transactional
    public Order processCheckout(CheckoutRequestDTO checkoutRequest) {
        logger.info("Processing checkout for cart ID: {}", checkoutRequest.getCartId());
        
        // Validate checkout request
        validateCheckoutRequest(checkoutRequest);
        
        // Get the shopping cart
        ShoppingCart cart = shoppingCartService.getCartById(checkoutRequest.getCartId());
        
        // Calculate all costs
        Map<String, BigDecimal> costs = calculateCheckoutCosts(
                checkoutRequest.getCartId(),
                checkoutRequest.getShippingMethod(),
                checkoutRequest.getDiscountCode()
        );
        
        // Create order from cart
        Order newOrder = orderService.createOrderFromCart(
                cart,
                cart.getUserId(),
                checkoutRequest.getShippingMethod(),
                costs
        );
        
        // Create shipping information for the order
        ShippingInfo shippingInfo = new ShippingInfo();
        shippingInfo.setOrder(newOrder);
        shippingInfo.setRecipientName(checkoutRequest.getShippingInfo().getRecipientName());
        shippingInfo.setAddress(checkoutRequest.getShippingInfo().getAddress());
        shippingInfo.setCity(checkoutRequest.getShippingInfo().getCity());
        shippingInfo.setState(checkoutRequest.getShippingInfo().getState());
        shippingInfo.setZipCode(checkoutRequest.getShippingInfo().getZipCode());
        shippingInfo.setCountry(checkoutRequest.getShippingInfo().getCountry());
        shippingInfo.setPhoneNumber(checkoutRequest.getShippingInfo().getPhoneNumber());
        shippingInfo.setShippingMethod(checkoutRequest.getShippingMethod());
        
        // TODO: Process payment
        // For now, assume payment is successful and update order status
        newOrder.setOrderStatus(OrderStatus.PAYMENT_CONFIRMED);
        
        // Clear the shopping cart after successful checkout
        shoppingCartService.clearCart(checkoutRequest.getCartId());
        
        logger.info("Checkout completed successfully for order: {}", newOrder.getOrderId());
        return newOrder;
    }
    
    /**
     * Calculates a checkout summary with all costs for a cart.
     *
     * @param cartId the ID of the shopping cart
     * @param shippingMethod the selected shipping method
     * @param discountCode optional discount code to apply
     * @return a checkout summary with all calculated costs
     */
    @Override
    public CheckoutSummaryDTO calculateCheckoutSummary(Long cartId, ShippingMethod shippingMethod, String discountCode) {
        logger.debug("Calculating checkout summary for cart ID: {}", cartId);
        
        Map<String, BigDecimal> costs = calculateCheckoutCosts(cartId, shippingMethod, discountCode);
        
        // Create checkout summary
        CheckoutSummaryDTO summary = new CheckoutSummaryDTO();
        summary.setCartId(cartId);
        summary.setSubtotal(costs.get("subtotal"));
        summary.setShippingCost(costs.get("shipping"));
        summary.setTax(costs.get("tax"));
        summary.setDiscount(costs.get("discount"));
        summary.setTotal(costs.get("total"));
        summary.setShippingMethod(shippingMethod);
        summary.setDiscountCode(discountCode);
        
        return summary;
    }
    
    /**
     * Calculates all costs for a checkout including subtotal, shipping, tax, and discounts.
     *
     * @param cartId the ID of the shopping cart
     * @param shippingMethod the selected shipping method
     * @param discountCode optional discount code to apply
     * @return a map of calculated costs
     */
    private Map<String, BigDecimal> calculateCheckoutCosts(Long cartId, ShippingMethod shippingMethod, String discountCode) {
        // Get cart
        ShoppingCart cart = shoppingCartService.getCartById(cartId);
        
        // Calculate subtotal from cart items
        BigDecimal subtotal = shoppingCartService.calculateCartTotal(cartId);
        
        // Calculate shipping cost
        BigDecimal shippingCost = shippingService.calculateShippingCost(subtotal, shippingMethod);
        
        // Apply discount if provided
        BigDecimal discount = BigDecimal.ZERO;
        if (discountCode != null && !discountCode.trim().isEmpty()) {
            try {
                discount = discountService.calculateDiscount(discountCode, subtotal);
            } catch (Exception e) {
                logger.warn("Failed to apply discount code: {}", discountCode, e);
                // Continue without applying the discount
            }
        }
        
        // Calculate tax based on subtotal (after discount)
        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal tax = taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        
        // Calculate total
        BigDecimal total = subtotal.add(shippingCost).add(tax).subtract(discount);
        
        // Put all costs in a map
        Map<String, BigDecimal> costs = new HashMap<>();
        costs.put("subtotal", subtotal);
        costs.put("shipping", shippingCost);
        costs.put("tax", tax);
        costs.put("discount", discount);
        costs.put("total", total);
        
        return costs;
    }
    
    /**
     * Validates a checkout request to ensure it contains all required information.
     *
     * @param checkoutRequest the checkout request to validate
     * @throws IllegalArgumentException if the request is invalid
     */
    private void validateCheckoutRequest(CheckoutRequestDTO checkoutRequest) {
        if (checkoutRequest == null) {
            throw new IllegalArgumentException("Checkout request cannot be null");
        }
        
        if (checkoutRequest.getCartId() == null) {
            throw new IllegalArgumentException("Shopping cart ID is required");
        }
        
        if (checkoutRequest.getShippingMethod() == null) {
            throw new IllegalArgumentException("Shipping method is required");
        }
        
        if (checkoutRequest.getShippingInfo() == null) {
            throw new IllegalArgumentException("Shipping information is required");
        }
        
        // Validate shipping info
        if (checkoutRequest.getShippingInfo().getAddress() == null || 
            checkoutRequest.getShippingInfo().getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping address is required");
        }
        
        if (checkoutRequest.getShippingInfo().getCity() == null || 
            checkoutRequest.getShippingInfo().getCity().trim().isEmpty()) {
            throw new IllegalArgumentException("City is required");
        }
        
        if (checkoutRequest.getShippingInfo().getZipCode() == null || 
            checkoutRequest.getShippingInfo().getZipCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Zip code is required");
        }
        
        // TODO: Add more validations for payment information
    }
}