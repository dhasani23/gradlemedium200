package com.gradlemedium200.ordermanagement.controller;

import com.gradlemedium200.ordermanagement.dto.CheckoutRequestDTO;
import com.gradlemedium200.ordermanagement.dto.CheckoutSummaryDTO;
import com.gradlemedium200.ordermanagement.dto.OrderDTO;
import com.gradlemedium200.ordermanagement.mapper.OrderMapper;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import com.gradlemedium200.ordermanagement.service.CheckoutService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller that handles checkout process API endpoints.
 * This controller provides endpoints for checkout operations and total calculations.
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {
    
    private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);
    
    private final CheckoutService checkoutService;
    private final OrderMapper orderMapper;

    /**
     * Constructor for dependency injection.
     *
     * @param checkoutService Service for checkout operations
     * @param orderMapper     Mapper for converting between Order entities and DTOs
     */
    @Autowired
    public CheckoutController(CheckoutService checkoutService, OrderMapper orderMapper) {
        this.checkoutService = checkoutService;
        this.orderMapper = orderMapper;
    }

    /**
     * REST endpoint to process checkout.
     * This method handles the checkout process for a shopping cart and creates an order.
     *
     * @param checkoutRequest Data containing all checkout information
     * @return ResponseEntity containing the created order details or error response
     */
    @PostMapping
    public ResponseEntity<OrderDTO> checkout(@RequestBody @Validated CheckoutRequestDTO checkoutRequest) {
        logger.info("Processing checkout request for cartId: {}", checkoutRequest.getCartId());
        
        try {
            // Process the checkout and create the order
            Order order = checkoutService.processCheckout(checkoutRequest);
            
            // Map the order entity to DTO for the response
            OrderDTO orderDTO = orderMapper.toDto(order);
            
            logger.info("Checkout successful, order created with ID: {}", orderDTO.getOrderId());
            return new ResponseEntity<>(orderDTO, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Error during checkout process", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to calculate order totals before checkout.
     * This method calculates the various cost components of an order based on
     * cart contents, discount code, and shipping method.
     *
     * @param cartId         The ID of the shopping cart
     * @param discountCode   Optional discount code to apply
     * @param shippingMethod The selected shipping method
     * @return ResponseEntity containing a map of calculated totals
     */
    @GetMapping("/calculate-totals")
    public ResponseEntity<Map<String, BigDecimal>> calculateTotals(
            @RequestParam Long cartId,
            @RequestParam(required = false) String discountCode,
            @RequestParam ShippingMethod shippingMethod) {
        
        logger.info("Calculating totals for cartId: {}, shipping method: {}, discount code: {}", 
                cartId, shippingMethod, discountCode);
        
        try {
            // Get total calculations from service
            CheckoutSummaryDTO summary = checkoutService.calculateCheckoutSummary(cartId, shippingMethod, discountCode);
            
            // Create a map with the summary values
            Map<String, BigDecimal> totals = new HashMap<>();
            totals.put("subtotal", summary.getSubtotal());
            totals.put("shipping", summary.getShippingCost());
            totals.put("tax", summary.getTax());
            totals.put("discount", summary.getDiscount());
            totals.put("total", summary.getTotal());
            
            logger.debug("Totals calculated successfully: {}", totals);
            return ResponseEntity.ok(totals);
        } catch (IllegalArgumentException e) {
            // For invalid input parameters
            logger.warn("Invalid request parameters: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            // For other exceptions like EmptyCartException
            logger.error("Error calculating totals", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Validates a discount code without applying it.
     * 
     * @param discountCode The discount code to validate
     * @return ResponseEntity containing validity status
     * 
     * TODO: Implement this method when discount validation service is available
     */
    @GetMapping("/validate-discount")
    public ResponseEntity<Map<String, Object>> validateDiscountCode(@RequestParam String discountCode) {
        // This is a placeholder for future implementation
        logger.info("Discount code validation requested for code: {}", discountCode);
        
        Map<String, Object> response = new HashMap<>();
        response.put("valid", false);
        response.put("message", "Discount code validation not implemented yet");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Gets available shipping methods and their costs for a given cart.
     * 
     * @param cartId The ID of the shopping cart
     * @return ResponseEntity containing available shipping methods and their costs
     * 
     * FIXME: Implement proper shipping cost calculation based on cart contents and delivery address
     */
    @GetMapping("/shipping-methods")
    public ResponseEntity<Map<ShippingMethod, BigDecimal>> getShippingMethods(@RequestParam Long cartId) {
        // This is a simplified implementation
        logger.info("Retrieving shipping methods for cartId: {}", cartId);
        
        Map<ShippingMethod, BigDecimal> shippingCosts = new HashMap<>();
        shippingCosts.put(ShippingMethod.STANDARD, new BigDecimal("5.99"));
        shippingCosts.put(ShippingMethod.EXPRESS, new BigDecimal("12.99"));
        shippingCosts.put(ShippingMethod.NEXT_DAY, new BigDecimal("24.99"));
        shippingCosts.put(ShippingMethod.SAME_DAY, new BigDecimal("34.99"));
        shippingCosts.put(ShippingMethod.PICKUP, BigDecimal.ZERO);
        
        return ResponseEntity.ok(shippingCosts);
    }
}