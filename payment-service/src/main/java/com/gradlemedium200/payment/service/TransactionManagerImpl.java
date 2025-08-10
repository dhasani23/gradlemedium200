package com.gradlemedium200.payment.service;

import com.gradlemedium200.payment.api.TransactionManager;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.TransactionStatus;
import com.gradlemedium200.payment.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of transaction manager that handles recording and querying transactions.
 * This class provides functionality to create, update, and find transaction records
 * associated with payments processed through the system.
 */
@Service
public class TransactionManagerImpl implements TransactionManager {

    private final TransactionRepository transactionRepository;

    /**
     * Constructor for dependency injection of required components.
     *
     * @param transactionRepository Repository for transaction data persistence
     */
    @Autowired
    public TransactionManagerImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Creates and persists a new transaction record for a payment.
     * Initializes the transaction with INITIATED status.
     *
     * @param payment     The payment associated with this transaction
     * @param gatewayName The name of the payment gateway to be used
     * @return The created transaction entity
     */
    @Override
    @Transactional
    public Transaction createTransaction(Payment payment, String gatewayName) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when creating a transaction");
        }
        
        if (gatewayName == null || gatewayName.trim().isEmpty()) {
            throw new IllegalArgumentException("Gateway name cannot be null or empty");
        }

        Transaction transaction = new Transaction();
        transaction.setPayment(payment);
        transaction.setGatewayName(gatewayName);
        transaction.setAmount(payment.getAmount());
        transaction.setStatus(TransactionStatus.INITIATED);
        transaction.setCreatedAt(LocalDateTime.now());
        
        // FIXME: Consider setting a transaction reference code for easier tracking
        
        return transactionRepository.save(transaction);
    }

    /**
     * Updates an existing transaction record.
     * This method can be used to update the status, response codes, or other attributes of a transaction.
     *
     * @param transaction The transaction to update
     * @return The updated transaction entity
     */
    @Override
    @Transactional
    public Transaction updateTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        
        if (transaction.getId() == null) {
            throw new IllegalArgumentException("Transaction ID cannot be null when updating");
        }
        
        // Check if the transaction exists before updating
        if (!transactionRepository.existsById(transaction.getId())) {
            throw new IllegalArgumentException("Transaction with ID " + transaction.getId() + " not found");
        }
        
        // If the transaction is being marked as completed, set the completedAt timestamp
        if (TransactionStatus.COMPLETED.equals(transaction.getStatus()) && transaction.getCompletedAt() == null) {
            transaction.setCompletedAt(LocalDateTime.now());
        }
        
        return transactionRepository.save(transaction);
    }

    /**
     * Finds a transaction by its ID.
     *
     * @param id The ID of the transaction to find
     * @return The found transaction entity or null if not found
     * @throws IllegalArgumentException if id is null
     */
    @Override
    @Transactional(readOnly = true)
    public Transaction findTransactionById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Transaction ID cannot be null when searching");
        }
        
        return transactionRepository.findById(id).orElse(null);
    }

    /**
     * Finds all transactions for a specific payment.
     *
     * @param payment The payment to find transactions for
     * @return List of transactions associated with the payment
     * @throws IllegalArgumentException if payment is null
     */
    @Override
    @Transactional(readOnly = true)
    public List<Transaction> findTransactionsByPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when searching for transactions");
        }
        
        return transactionRepository.findByPayment(payment);
    }

    /**
     * Finds a transaction by its gateway transaction ID.
     * This is useful when processing callbacks from payment gateways.
     *
     * @param gatewayTransactionId The gateway transaction ID to search for
     * @return The found transaction entity or null if not found
     * @throws IllegalArgumentException if gatewayTransactionId is null or empty
     */
    @Override
    @Transactional(readOnly = true)
    public Transaction findTransactionByGatewayId(String gatewayTransactionId) {
        if (gatewayTransactionId == null || gatewayTransactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Gateway transaction ID cannot be null or empty");
        }
        
        Optional<Transaction> transaction = transactionRepository.findByGatewayTransactionId(gatewayTransactionId);
        return transaction.orElse(null);
    }
    
    // TODO: Add method to find transactions by status for reporting and monitoring purposes
    
    // TODO: Add method to find transactions by date range for financial reconciliation
}