package com.gradlemedium200.webapi.controller;

import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.service.OrderService;
import com.gradlemedium200.webapi.model.ApiResponse;
import com.gradlemedium200.webapi.model.request.OrderRequest;
import com.gradlemedium200.webapi.model.request.OrderStatusRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller for order-related endpoints, handling order creation, tracking, and management
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController implements ApiController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private static final String API_VERSION = "v1";
    private static final String BASE_PATH = "/api/v1/orders";
    
    private final OrderService orderService;
    
    /**
     * Constructor with order service
     * 
     * @param orderService Service for order operations
     */
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * Get the API version supported by this controller
     * 
     * @return API version string
     */
    @Override
    public String getApiVersion() {
        return API_VERSION;
    }
    
    /**
     * Get the base request path for this controller
     * 
     * @return Base path string
     */
    @Override
    public String getBasePath() {
        return BASE_PATH;
    }
    
    /**
     * Create a new order
     * 
     * @param orderRequest Order creation request
     * @return Response with created order details
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        logger.info("Creating new order for user: {}", orderRequest.getUserId());
        
        try {
            // In a real implementation, we would map the OrderRequest to appropriate input for OrderService
            // For demonstration purposes, we'll just create an order from the shopping cart
            // FIXME: Implement proper mapping from OrderRequest to actual order creation
            Order order = orderService.createOrder(orderRequest.getUserId(), null); 
            
            logger.info("Order created successfully with ID: {}", order.getOrderId());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("success", "Order created successfully", order, System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to create order: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse("error", "Failed to create order: " + e.getMessage(), null, System.currentTimeMillis()));
        }
    }
    
    /**
     * Get order details by ID
     * 
     * @param orderId Order ID
     * @return Response with order details
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse> getOrderById(@PathVariable Long orderId) {
        logger.info("Fetching order details for ID: {}", orderId);
        
        try {
            // Convert Long to String as our service expects String orderId based on the blueprint
            Order order = orderService.getOrderById(orderId.toString());
            
            if (order == null) {
                logger.warn("Order not found with ID: {}", orderId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Order not found", null, System.currentTimeMillis()));
            }
            
            return ResponseEntity.ok(new ApiResponse("success", "Order details retrieved", order, System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to get order: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse("error", "Failed to get order: " + e.getMessage(), null, System.currentTimeMillis()));
        }
    }
    
    /**
     * Get orders for a specific user
     * 
     * @param userId User ID
     * @param page Page number (0-based)
     * @param size Page size
     * @return Response with list of user orders
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUserOrders(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Fetching orders for user: {}, page: {}, size: {}", userId, page, size);
        
        try {
            // Get all orders for the user - in a real implementation we would use pagination
            List<Order> orders = orderService.getOrdersByUserId(userId);
            
            // TODO: Implement proper pagination for orders
            
            return ResponseEntity.ok(new ApiResponse("success", "User orders retrieved", orders, System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to get user orders: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse("error", "Failed to get user orders: " + e.getMessage(), null, System.currentTimeMillis()));
        }
    }
    
    /**
     * Cancel an order
     * 
     * @param orderId Order ID
     * @return Response with canceled order details
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse> cancelOrder(@PathVariable Long orderId) {
        logger.info("Canceling order with ID: {}", orderId);
        
        try {
            Order canceledOrder = orderService.cancelOrder(orderId.toString());
            return ResponseEntity.ok(new ApiResponse("success", "Order canceled successfully", canceledOrder, System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to cancel order: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse("error", "Failed to cancel order: " + e.getMessage(), null, System.currentTimeMillis()));
        }
    }
    
    /**
     * Update order status
     * 
     * @param orderId Order ID
     * @param statusRequest Status update request
     * @return Response with updated order details
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusRequest statusRequest) {
        
        logger.info("Updating status for order ID: {} to {}", orderId, statusRequest.getStatus());
        
        try {
            // Convert string status to enum - with proper validation in a real implementation
            OrderStatus orderStatus;
            try {
                orderStatus = OrderStatus.valueOf(statusRequest.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid order status: {}", statusRequest.getStatus());
                return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "Invalid order status", null, System.currentTimeMillis()));
            }
            
            Order updatedOrder = orderService.updateOrderStatus(orderId.toString(), orderStatus);
            
            // Add notes to order if provided - would be implemented in a real system
            if (statusRequest.getNotes() != null && !statusRequest.getNotes().trim().isEmpty()) {
                // TODO: Implement adding notes to order status change history
                logger.info("Status notes: {}", statusRequest.getNotes());
            }
            
            return ResponseEntity.ok(new ApiResponse("success", "Order status updated", updatedOrder, System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to update order status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse("error", "Failed to update order status: " + e.getMessage(), null, System.currentTimeMillis()));
        }
    }
}