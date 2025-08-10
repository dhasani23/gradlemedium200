package com.gradlemedium200.ordermanagement.controller;

import com.gradlemedium200.ordermanagement.dto.OrderDTO;
import com.gradlemedium200.ordermanagement.mapper.OrderMapper;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.service.OrderService;
import com.gradlemedium200.ordermanagement.exception.OrderNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller that handles order-related API endpoints.
 * This controller provides APIs for retrieving, updating, and canceling orders.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    /**
     * Constructor for OrderController.
     *
     * @param orderService Service for order operations
     * @param orderMapper Mapper for converting between Order entities and DTOs
     */
    @Autowired
    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param orderId The unique identifier of the order
     * @return ResponseEntity containing the order data or an error response
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable String orderId) {
        logger.info("Retrieving order with ID: {}", orderId);
        
        try {
            Order order = orderService.getOrderById(orderId);
            OrderDTO orderDTO = orderMapper.toDTO(order);
            return ResponseEntity.ok(orderDTO);
        } catch (OrderNotFoundException e) {
            logger.error("Order not found with ID: {}", orderId, e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error retrieving order with ID: {}", orderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user
     * @return ResponseEntity containing a list of orders or an error response
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDTO>> getOrdersByUser(@PathVariable Long userId) {
        logger.info("Retrieving orders for user with ID: {}", userId);
        
        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            List<OrderDTO> orderDTOs = orderMapper.toDTOList(orders);
            return ResponseEntity.ok(orderDTOs);
        } catch (Exception e) {
            logger.error("Error retrieving orders for user with ID: {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates the status of an order.
     *
     * @param orderId The unique identifier of the order
     * @param status The new status for the order
     * @return ResponseEntity containing the updated order data or an error response
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable String orderId,
            @RequestParam OrderStatus status) {
        logger.info("Updating status of order {} to {}", orderId, status);
        
        try {
            Order updatedOrder = orderService.updateOrderStatus(orderId, status);
            OrderDTO orderDTO = orderMapper.toDTO(updatedOrder);
            return ResponseEntity.ok(orderDTO);
        } catch (OrderNotFoundException e) {
            logger.error("Order not found with ID: {} when updating status", orderId, e);
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid status update request for order {}: {}", orderId, e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error updating status for order with ID: {}", orderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Cancels an order by ID.
     *
     * @param orderId The unique identifier of the order to cancel
     * @return ResponseEntity containing the canceled order data or an error response
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable String orderId) {
        logger.info("Canceling order with ID: {}", orderId);
        
        try {
            Order canceledOrder = orderService.cancelOrder(orderId);
            OrderDTO orderDTO = orderMapper.toDTO(canceledOrder);
            return ResponseEntity.ok(orderDTO);
        } catch (OrderNotFoundException e) {
            logger.error("Order not found with ID: {} when attempting to cancel", orderId, e);
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            // This would be thrown if order cannot be canceled due to its status
            logger.error("Cannot cancel order with ID: {} due to its current state", orderId, e);
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null); // FIXME: Consider returning error details in the body
        } catch (Exception e) {
            logger.error("Error canceling order with ID: {}", orderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint to retrieve recent orders with pagination
    
    // TODO: Add endpoint to add items to an existing order
}