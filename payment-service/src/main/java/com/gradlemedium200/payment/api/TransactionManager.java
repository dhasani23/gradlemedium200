package com.gradlemedium200.payment.api;

import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.Payment;

import java.util.List;

/**
 * Interface for managing payment transactions.
 * Provides methods to create, update and find payment transactions.
 * 
 * @since 1.0
 */
public interface TransactionManager {

    /**
     * Creates a new transaction record for a payment.
     * 
     * @param payment the payment for which to create a transaction
     * @param gatewayName the name of the payment gateway to process the transaction
     * @return the created transaction
     * @throws IllegalArgumentException if payment is null or gatewayName is null or empty
     */
    Transaction createTransaction(Payment payment, String gatewayName);
    
    /**
     * Updates an existing transaction record.
     * 
     * @param transaction the transaction to update
     * @return the updated transaction
     * @throws IllegalArgumentException if transaction is null
     * @throws javax.persistence.EntityNotFoundException if the transaction doesn't exist
     */
    Transaction updateTransaction(Transaction transaction);
    
    /**
     * Finds a transaction by its ID.
     * 
     * @param id the ID of the transaction to find
     * @return the transaction with the specified ID, or null if not found
     * @throws IllegalArgumentException if id is null
     */
    Transaction findTransactionById(Long id);
    
    /**
     * Finds all transactions for a specific payment.
     * 
     * @param payment the payment for which to find transactions
     * @return a list of transactions for the specified payment, or an empty list if none found
     * @throws IllegalArgumentException if payment is null
     */
    List<Transaction> findTransactionsByPayment(Payment payment);
    
    /**
     * Finds a transaction by its gateway transaction ID.
     * 
     * @param gatewayTransactionId the gateway-specific transaction ID
     * @return the transaction with the specified gateway ID, or null if not found
     * @throws IllegalArgumentException if gatewayTransactionId is null or empty
     */
    Transaction findTransactionByGatewayId(String gatewayTransactionId);
    
    // TODO: Consider adding methods for transaction reporting and analytics
    
    // TODO: Add method to handle transaction refunds
    
    // FIXME: The current transaction query methods don't support pagination
}