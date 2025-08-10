package com.gradlemedium200.ordermanagement.controller;

import com.gradlemedium200.ordermanagement.dto.OrderDTO;
import com.gradlemedium200.ordermanagement.mapper.OrderMapper;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.service.OrderHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller that handles order history API endpoints.
 * 
 * This controller provides endpoints to retrieve order history for a user with various
 * filtering options including date ranges and order status.
 */
@RestController
@RequestMapping("/api/orders/history")
public class OrderHistoryController {

    private static final Logger logger = LoggerFactory.getLogger(OrderHistoryController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private final OrderHistoryService orderHistoryService;
    private final OrderMapper orderMapper;

    /**
     * Constructor for OrderHistoryController.
     * 
     * @param orderHistoryService Service for order history operations
     * @param orderMapper Mapper for converting between Order entities and DTOs
     */
    @Autowired
    public OrderHistoryController(OrderHistoryService orderHistoryService, OrderMapper orderMapper) {
        this.orderHistoryService = orderHistoryService;
        this.orderMapper = orderMapper;
    }

    /**
     * REST endpoint to get order history for a user.
     * 
     * @param userId The unique identifier of the user
     * @return ResponseEntity containing a list of OrderDTOs or appropriate error response
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<OrderDTO>> getOrderHistory(@PathVariable Long userId) {
        logger.info("Retrieving order history for user: {}", userId);
        
        try {
            List<Order> orders = orderHistoryService.getOrderHistory(userId);
            List<OrderDTO> orderDTOs = orders.stream()
                    .map(orderMapper::toDTO)
                    .collect(Collectors.toList());
            
            logger.debug("Found {} orders for user {}", orderDTOs.size(), userId);
            return ResponseEntity.ok(orderDTOs);
        } catch (Exception e) {
            logger.error("Failed to retrieve order history for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to get order history for a user within a date range.
     * 
     * @param userId The unique identifier of the user
     * @param startDate The start date of the range (inclusive) in ISO format (YYYY-MM-DD)
     * @param endDate The end date of the range (inclusive) in ISO format (YYYY-MM-DD)
     * @return ResponseEntity containing a list of OrderDTOs or appropriate error response
     */
    @GetMapping("/{userId}/date-range")
    public ResponseEntity<List<OrderDTO>> getOrderHistoryByDateRange(
            @PathVariable Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        logger.info("Retrieving order history for user {} between dates {} and {}", userId, startDate, endDate);
        
        try {
            // Parse the date strings to LocalDate
            LocalDate start = LocalDate.parse(startDate, DATE_FORMATTER);
            LocalDate end = LocalDate.parse(endDate, DATE_FORMATTER);
            
            // Validate date range
            if (start.isAfter(end)) {
                logger.warn("Invalid date range: start date {} is after end date {}", startDate, endDate);
                return ResponseEntity.badRequest().build();
            }
            
            List<Order> orders = orderHistoryService.getOrderHistory(userId, start, end);
            List<OrderDTO> orderDTOs = orders.stream()
                    .map(orderMapper::toDTO)
                    .collect(Collectors.toList());
            
            logger.debug("Found {} orders for user {} within date range", orderDTOs.size(), userId);
            return ResponseEntity.ok(orderDTOs);
        } catch (DateTimeParseException e) {
            logger.error("Invalid date format: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Failed to retrieve order history by date range for user {}: {}", 
                    userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to get order history for a user filtered by status.
     * 
     * @param userId The unique identifier of the user
     * @param status The status to filter orders by (e.g., DELIVERED, PROCESSING)
     * @return ResponseEntity containing a list of OrderDTOs or appropriate error response
     */
    @GetMapping("/{userId}/status/{status}")
    public ResponseEntity<List<OrderDTO>> getOrderHistoryByStatus(
            @PathVariable Long userId,
            @PathVariable String status) {
        
        logger.info("Retrieving order history for user {} with status {}", userId, status);
        
        try {
            // Convert the status string to OrderStatus enum
            OrderStatus orderStatus;
            try {
                orderStatus = OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid order status: {}", status);
                return ResponseEntity.badRequest().build();
            }
            
            List<Order> orders = orderHistoryService.getOrderHistoryByStatus(userId, orderStatus);
            List<OrderDTO> orderDTOs = orders.stream()
                    .map(orderMapper::toDTO)
                    .collect(Collectors.toList());
            
            logger.debug("Found {} orders for user {} with status {}", orderDTOs.size(), userId, status);
            return ResponseEntity.ok(orderDTOs);
        } catch (Exception e) {
            logger.error("Failed to retrieve order history by status for user {}: {}", 
                    userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Alternative endpoint to get order history by status using query parameter.
     * This provides more flexibility in how clients can request filtered order history.
     * 
     * @param userId The unique identifier of the user
     * @param status The status to filter orders by
     * @return ResponseEntity containing a list of OrderDTOs or appropriate error response
     */
    @GetMapping("/{userId}/filter")
    public ResponseEntity<List<OrderDTO>> getOrderHistoryByStatusParam(
            @PathVariable Long userId,
            @RequestParam String status) {
            
        // Delegate to the path variable version to avoid code duplication
        return getOrderHistoryByStatus(userId, status);
    }
    
    /**
     * Combines filtering by both date range and status.
     * 
     * @param userId The unique identifier of the user
     * @param startDate The start date of the range (inclusive)
     * @param endDate The end date of the range (inclusive)
     * @param status The status to filter orders by
     * @return ResponseEntity containing a list of filtered OrderDTOs
     */
    @GetMapping("/{userId}/advanced-filter")
    public ResponseEntity<List<OrderDTO>> getOrderHistoryWithCombinedFilters(
            @PathVariable Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String status) {
        
        logger.info("Advanced filtering of order history for user {} with params: startDate={}, endDate={}, status={}", 
                userId, startDate, endDate, status);
        
        try {
            // Get all orders for the user first
            List<Order> allOrders = orderHistoryService.getOrderHistory(userId);
            
            // Apply date filtering if provided
            if (startDate != null && endDate != null) {
                LocalDate start = LocalDate.parse(startDate, DATE_FORMATTER);
                LocalDate end = LocalDate.parse(endDate, DATE_FORMATTER);
                
                if (start.isAfter(end)) {
                    return ResponseEntity.badRequest().build();
                }
                
                // Filter orders by date
                allOrders = allOrders.stream()
                    .filter(order -> {
                        LocalDate orderDate = order.getOrderDate().toLocalDate();
                        return !orderDate.isBefore(start) && !orderDate.isAfter(end);
                    })
                    .collect(Collectors.toList());
            }
            
            // Apply status filtering if provided
            if (status != null && !status.isEmpty()) {
                try {
                    OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                    allOrders = allOrders.stream()
                        .filter(order -> order.getOrderStatus() == orderStatus)
                        .collect(Collectors.toList());
                } catch (IllegalArgumentException e) {
                    logger.warn("Invalid order status in advanced filter: {}", status);
                    return ResponseEntity.badRequest().build();
                }
            }
            
            // Convert to DTOs
            List<OrderDTO> orderDTOs = allOrders.stream()
                    .map(orderMapper::toDTO)
                    .collect(Collectors.toList());
            
            logger.debug("Advanced filter returned {} orders for user {}", orderDTOs.size(), userId);
            return ResponseEntity.ok(orderDTOs);
            
        } catch (DateTimeParseException e) {
            logger.error("Invalid date format in advanced filter: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Failed to apply advanced filtering for user {}: {}", 
                    userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add pagination support for large result sets
    // TODO: Add sorting options (by date, by total amount, etc.)
}