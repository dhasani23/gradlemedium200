package com.gradlemedium200.ordermanagement.service;

import java.time.LocalDate;
import java.util.List;

import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;

/**
 * Service interface for retrieving order history.
 * 
 * This interface provides methods to fetch a user's order history with various 
 * filtering options including date ranges and order status.
 */
public interface OrderHistoryService {
    
    /**
     * Retrieves the complete order history for a specific user.
     * 
     * @param userId The unique identifier of the user
     * @return List of orders placed by the user, sorted by order date (newest first)
     */
    List<Order> getOrderHistory(Long userId);
    
    /**
     * Retrieves order history for a user within a specified date range.
     * 
     * @param userId The unique identifier of the user
     * @param startDate The start date of the range (inclusive)
     * @param endDate The end date of the range (inclusive)
     * @return List of orders placed by the user within the date range, sorted by order date (newest first)
     * @throws IllegalArgumentException if startDate is after endDate
     */
    List<Order> getOrderHistory(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Retrieves order history for a user filtered by a specific order status.
     * 
     * @param userId The unique identifier of the user
     * @param status The status to filter orders by (e.g., DELIVERED, PROCESSING)
     * @return List of orders placed by the user having the specified status, sorted by order date (newest first)
     */
    List<Order> getOrderHistoryByStatus(Long userId, OrderStatus status);
}