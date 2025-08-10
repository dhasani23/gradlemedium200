package com.gradlemedium200.ordermanagement.repository;

import com.gradlemedium200.ordermanagement.model.ShippingInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for ShippingInfo entity operations.
 */
@Repository
public interface ShippingInfoRepository extends JpaRepository<ShippingInfo, Long> {
    
    /**
     * Find shipping information by order ID.
     *
     * @param orderId the order ID
     * @return an Optional containing the shipping information if found
     */
    Optional<ShippingInfo> findByOrderOrderId(String orderId);
    
    /**
     * Check if shipping information exists for an order.
     *
     * @param orderId the order ID
     * @return true if shipping information exists for the order
     */
    boolean existsByOrderOrderId(String orderId);
}