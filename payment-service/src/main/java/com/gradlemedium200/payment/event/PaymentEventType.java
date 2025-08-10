package com.gradlemedium200.payment.event;

/**
 * Enum representing different types of payment events that can occur
 * in the payment processing lifecycle.
 */
public enum PaymentEventType {
    
    /**
     * Event triggered when a payment is initially created
     */
    CREATED,
    
    /**
     * Event triggered when a payment is successfully processed
     */
    PROCESSED,
    
    /**
     * Event triggered when a payment processing fails
     */
    FAILED,
    
    /**
     * Event triggered when a payment is refunded
     */
    REFUNDED
}