package com.gradlemedium200.payment.model;

/**
 * Enumeration of possible payment statuses throughout the payment lifecycle.
 * This enum represents the various states a payment can be in during its lifecycle.
 */
public enum PaymentStatus {
    /**
     * Payment has been initiated but not yet processed
     */
    PENDING,
    
    /**
     * Payment is currently being processed by the payment gateway
     */
    PROCESSING,
    
    /**
     * Payment has been successfully processed and completed
     */
    COMPLETED,
    
    /**
     * Payment processing has failed
     */
    FAILED,
    
    /**
     * Payment has been refunded to the customer
     */
    REFUNDED,
    
    /**
     * Payment has been cancelled before processing
     */
    CANCELLED
}