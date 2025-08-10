package com.gradlemedium200.ordermanagement.repository;

import com.gradlemedium200.ordermanagement.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for OrderItem entity operations.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Find order items by order ID.
     *
     * @param orderId the order ID
     * @return a list of order items for the order
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Find order items by product ID.
     *
     * @param productId the product ID
     * @return a list of order items for the product
     */
    List<OrderItem> findByProductId(Long productId);
    
    /**
     * Find order items by order ID and product ID.
     *
     * @param orderId the order ID
     * @param productId the product ID
     * @return a list of order items for the order and product
     */
    List<OrderItem> findByOrderIdAndProductId(Long orderId, Long productId);
    
    /**
     * Count the number of order items for a specific order.
     *
     * @param orderId the order ID
     * @return the count of order items for the order
     */
    long countByOrderId(Long orderId);
    
    /**
     * Calculate the total amount for an order from its items.
     *
     * @param orderId the order ID
     * @return the total amount for the order
     */
    @Query("SELECT SUM(oi.totalPrice) FROM OrderItem oi WHERE oi.order.id = :orderId")
    Double calculateOrderTotal(@Param("orderId") Long orderId);
}