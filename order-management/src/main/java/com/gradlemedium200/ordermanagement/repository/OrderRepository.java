package com.gradlemedium200.ordermanagement.repository;

import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Order entity operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find an order by its orderId field.
     *
     * @param orderId the order ID string
     * @return an Optional containing the order if found
     */
    Optional<Order> findByOrderId(String orderId);

    /**
     * Find orders by user ID.
     *
     * @param userId the user ID
     * @return a list of orders for the user
     */
    List<Order> findByUserId(Long userId);
    
    /**
     * Find paginated orders by user ID.
     *
     * @param userId the user ID
     * @param pageable pagination information
     * @return a page of orders for the user
     */
    Page<Order> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find orders by status.
     *
     * @param status the order status
     * @return a list of orders with the given status
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Find orders by user ID and status.
     *
     * @param userId the user ID
     * @param status the order status
     * @return a list of orders for the user with the given status
     */
    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);
    
    /**
     * Find orders created after a specific date.
     *
     * @param date the date after which orders were created
     * @return a list of orders created after the given date
     */
    List<Order> findByCreatedAtAfter(LocalDateTime date);
    
    /**
     * Find orders by their total amount greater than a threshold.
     *
     * @param amount the threshold amount
     * @return a list of orders with total amount greater than the threshold
     */
    List<Order> findByTotalGreaterThan(double amount);
    
    /**
     * Count the number of orders for a specific user.
     *
     * @param userId the user ID
     * @return the count of orders for the user
     */
    long countByUserId(Long userId);
    
    /**
     * Find recent orders for a user.
     *
     * @param userId the user ID
     * @param limit the maximum number of orders to return
     * @return a list of recent orders for the user
     */
    @Query(value = "SELECT o FROM Order o WHERE o.user.id = :userId ORDER BY o.createdAt DESC")
    List<Order> findRecentOrdersByUserId(@Param("userId") Long userId, Pageable pageable);
}