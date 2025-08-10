package com.gradlemedium200.payment.model;

/**
 * Enumeration of supported payment methods in the system.
 * This enum represents the different payment methods available to customers.
 */
public enum PaymentMethod {
    /**
     * Credit card payment method
     */
    CREDIT_CARD,
    
    /**
     * Debit card payment method
     */
    DEBIT_CARD,
    
    /**
     * PayPal payment method
     */
    PAYPAL,
    
    /**
     * Direct bank transfer payment method
     */
    BANK_TRANSFER
}