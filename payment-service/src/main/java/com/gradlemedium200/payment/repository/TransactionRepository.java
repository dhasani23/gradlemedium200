package com.gradlemedium200.payment.repository;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data repository for Transaction entity persistence.
 * Provides methods for accessing and manipulating transaction data in the database.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Finds all transactions associated with a specific payment.
     *
     * @param payment The payment object to search transactions for
     * @return A list of transactions associated with the given payment
     */
    List<Transaction> findByPayment(Payment payment);

    /**
     * Finds a transaction by its gateway transaction ID.
     * 
     * @param gatewayTransactionId The unique transaction ID provided by the payment gateway
     * @return An Optional containing the transaction if found, or empty otherwise
     */
    Optional<Transaction> findByGatewayTransactionId(String gatewayTransactionId);
    
    // TODO: Add method to find transactions by date range
    
    // TODO: Add method to find transactions by status and payment method
    
    /**
     * FIXME: Consider adding pagination support for large result sets
     * when implementing custom query methods
     */
}