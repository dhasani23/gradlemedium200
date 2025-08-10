package com.gradlemedium200.payment.api;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.Transaction;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Interface for processing payments through appropriate gateways.
 * 
 * This interface defines the contract for payment processing operations including
 * processing new payments, verifying existing transactions, and refunding payments
 * through the appropriate payment gateways.
 */
public interface PaymentProcessor {
    
    /**
     * Processes a payment using the appropriate gateway based on payment method.
     * 
     * @param payment The payment to be processed containing details like amount, currency, etc.
     * @param paymentDetails Additional details required for processing the payment such as
     *                      card information, account details, or gateway-specific parameters
     * @return Transaction object representing the processed payment
     * @throws PaymentProcessingException if the payment processing fails
     */
    Transaction processPayment(Payment payment, Map<String, String> paymentDetails);
    
    /**
     * Verifies a payment with the appropriate gateway.
     * 
     * @param transaction The transaction to verify
     * @return true if the payment is verified successfully, false otherwise
     * @throws PaymentVerificationException if verification process fails
     */
    boolean verifyPayment(Transaction transaction);
    
    /**
     * Refunds a payment through the appropriate gateway.
     * 
     * @param transaction The original transaction to be refunded
     * @param amount The amount to refund, which may be less than or equal to the original payment amount
     * @return Transaction object representing the refund transaction
     * @throws RefundProcessingException if the refund processing fails
     * @throws IllegalArgumentException if the refund amount is greater than the original payment amount
     */
    Transaction refundPayment(Transaction transaction, BigDecimal amount);
    
    /**
     * Checks if a specific payment gateway is available.
     * 
     * @param gatewayName the name of the payment gateway to check
     * @return true if the gateway is available, false otherwise
     */
    default boolean isGatewayAvailable(String gatewayName) {
        // Default implementation returns true
        // Implementing classes should override this method with actual gateway availability check
        return true;
    }
    
    /**
     * Returns the supported payment methods by this processor.
     * 
     * @return Map of supported payment method codes and their descriptions
     */
    default Map<String, String> getSupportedPaymentMethods() {
        // TODO: Implement a default set of payment methods
        throw new UnsupportedOperationException("getSupportedPaymentMethods not implemented");
    }
}