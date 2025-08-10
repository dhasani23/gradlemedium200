package com.gradlemedium200.payment.model;

/**
 * Enumeration of transaction statuses representing the state of the payment transaction.
 * 
 * This enum tracks the lifecycle of a payment transaction from initiation to completion,
 * failure, or refund. It is used by the Transaction entity and various payment processing
 * services to manage and report on transaction state.
 * 
 * @see com.gradlemedium200.payment.model.Transaction
 */
public enum TransactionStatus {
    
    /**
     * Transaction has been initiated but not yet sent to payment gateway.
     * This is the initial state when a transaction is created in the system.
     */
    INITIATED,
    
    /**
     * Transaction is currently being processed by the payment gateway.
     * The payment request has been sent to the gateway and we are waiting for confirmation.
     */
    PROCESSING,
    
    /**
     * Transaction has been successfully processed.
     * The payment gateway has confirmed the successful completion of the transaction.
     */
    COMPLETED,
    
    /**
     * Transaction processing has failed.
     * This could be due to various reasons such as insufficient funds, 
     * invalid payment details, or technical issues with the payment gateway.
     * 
     * TODO: Consider adding failure reason code as additional information
     */
    FAILED,
    
    /**
     * Transaction has been refunded.
     * The payment amount has been returned to the customer.
     * 
     * FIXME: Current implementation doesn't track partial refunds - needs enhancement
     */
    REFUNDED;
    
    /**
     * Determines if the transaction is in a terminal state (completed, failed, or refunded)
     * where no further processing is expected.
     * 
     * @return true if the transaction is in a terminal state
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED || this == REFUNDED;
    }
    
    /**
     * Determines if the transaction is in an active state (initiated or processing)
     * where further updates are expected.
     * 
     * @return true if the transaction is still active
     */
    public boolean isActive() {
        return this == INITIATED || this == PROCESSING;
    }
    
    /**
     * Determines if the transaction was successful.
     * 
     * @return true if the transaction is completed
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }
}