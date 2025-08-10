package com.gradlemedium200.ordermanagement.service.impl;

import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.repository.OrderRepository;
import com.gradlemedium200.ordermanagement.service.OrderHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the OrderHistoryService interface that retrieves order history for users.
 * 
 * This service provides methods to retrieve a user's order history with various filtering
 * options including date ranges and order status.
 */
@Service
public class OrderHistoryServiceImpl implements OrderHistoryService {

    private final OrderRepository orderRepository;

    /**
     * Constructs an OrderHistoryServiceImpl with required dependencies.
     * 
     * @param orderRepository Repository for order operations
     */
    @Autowired
    public OrderHistoryServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrderHistory(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        List<Order> userOrders = orderRepository.findByUserId(userId);
        
        // Sort orders by date (newest first)
        return userOrders.stream()
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrderHistory(Long userId, LocalDate startDate, LocalDate endDate) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        // Convert LocalDate to LocalDateTime to include the entire day range
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Order> allUserOrders = orderRepository.findByUserId(userId);
        
        // Filter orders by date range and sort by date (newest first)
        return allUserOrders.stream()
                .filter(order -> {
                    LocalDateTime orderDate = order.getOrderDate();
                    return !orderDate.isBefore(startDateTime) && !orderDate.isAfter(endDateTime);
                })
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrderHistoryByStatus(Long userId, OrderStatus status) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }
        
        List<Order> allUserOrders = orderRepository.findByUserId(userId);
        
        // Filter orders by status and sort by date (newest first)
        return allUserOrders.stream()
                .filter(order -> status.equals(order.getOrderStatus()))
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .collect(Collectors.toList());
    }
    
    /**
     * Retrieves recent orders for a user within the specified number of days.
     * This is a helper method that can be used by other services or controllers.
     * 
     * @param userId The unique identifier of the user
     * @param days Number of days to look back
     * @return List of recent orders placed by the user within the specified days
     * @throws IllegalArgumentException if days is negative
     */
    public List<Order> getRecentOrders(Long userId, int days) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (days < 0) {
            throw new IllegalArgumentException("Number of days cannot be negative");
        }
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        return getOrderHistory(userId, startDate, endDate);
    }
    
    /**
     * Retrieves order history summaries for analytics purposes.
     * This method provides a count of orders by status for a specific user.
     * 
     * @param userId The unique identifier of the user
     * @return A list of order counts grouped by order status
     * @throws IllegalArgumentException if userId is null
     * 
     * TODO: Implement more sophisticated analytics based on business requirements
     */
    public List<OrderStatusCount> getOrderStatusSummary(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        List<Order> userOrders = orderRepository.findByUserId(userId);
        List<OrderStatusCount> statusCounts = new ArrayList<>();
        
        // Count orders by status
        for (OrderStatus status : OrderStatus.values()) {
            long count = userOrders.stream()
                    .filter(order -> status.equals(order.getOrderStatus()))
                    .count();
            
            if (count > 0) {
                statusCounts.add(new OrderStatusCount(status, count));
            }
        }
        
        return statusCounts;
    }
    
    /**
     * Inner class to represent order count by status.
     */
    public static class OrderStatusCount {
        private final OrderStatus status;
        private final long count;
        
        public OrderStatusCount(OrderStatus status, long count) {
            this.status = status;
            this.count = count;
        }
        
        public OrderStatus getStatus() {
            return status;
        }
        
        public long getCount() {
            return count;
        }
    }
}