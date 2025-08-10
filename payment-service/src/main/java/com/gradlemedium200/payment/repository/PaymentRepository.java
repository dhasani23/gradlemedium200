package com.gradlemedium200.payment.repository;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for Payment entity persistence.
 * This interface provides methods to interact with Payment entities in the database.
 * It extends JpaRepository to inherit common CRUD operations and pagination support.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    /**
     * Finds all payments associated with a specific order.
     * 
     * @param orderId The ID of the order to find payments for
     * @return List of Payment entities associated with the given order ID
     */
    List<Payment> findByOrderId(Long orderId);
    
    /**
     * Finds a payment by customer reference and status.
     * This allows retrieving payments using the customer-provided reference
     * combined with a specific payment status.
     * 
     * @param customerReference The customer reference string
     * @param status The payment status
     * @return Optional containing the Payment if found, empty otherwise
     */
    Optional<Payment> findByCustomerReferenceAndStatus(String customerReference, PaymentStatus status);
    
    /**
     * TODO: Add method to find payments by status and date range for reporting
     */
    
    /**
     * FIXME: Consider adding pagination support for high-volume queries
     */
}