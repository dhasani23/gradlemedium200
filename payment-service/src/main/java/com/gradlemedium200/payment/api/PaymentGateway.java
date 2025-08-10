package com.gradlemedium200.payment.api;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.model.Transaction;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Interface for payment gateway integrations that process payments.
 * 
 * This interface defines the contract for all payment gateway implementations
 * in the system, providing standardized methods for processing payments,
 * verifying transactions, handling refunds, and checking gateway compatibility
 * with different payment methods.
 * 
 * Implementations of this interface connect to specific payment processors
 * such as PayPal, Stripe, etc.
 */
public interface PaymentGateway {

    /**
     * Processes a payment through the gateway and returns a transaction record.
     * 
     * @param payment The payment to be processed
     * @param paymentDetails Map containing gateway-specific payment details such as:
     *                      - Credit card information
     *                      - Token references
     *                      - Authentication data
     *                      - etc.
     * @return A Transaction object containing the results of the payment processing
     * @throws com.gradlemedium200.core.exception.BusinessException if there's an error processing the payment
     */
    Transaction processPayment(Payment payment, Map<String, String> paymentDetails);
    
    /**
     * Verifies a payment transaction with the gateway.
     * 
     * This method is used to confirm the status of a payment transaction
     * that was previously processed through the gateway.
     * 
     * @param transactionId The gateway-specific transaction ID to verify
     * @return true if the payment is verified as successful, false otherwise
     */
    boolean verifyPayment(String transactionId);
    
    /**
     * Processes a refund for a previous transaction.
     * 
     * @param originalTransaction The original transaction to be refunded
     * @param amount The amount to refund, which may be partial or full
     * @return A new Transaction object representing the refund transaction
     * @throws com.gradlemedium200.core.exception.BusinessException if the refund cannot be processed
     */
    Transaction refundPayment(Transaction originalTransaction, BigDecimal amount);
    
    /**
     * Returns the name of the payment gateway.
     * 
     * @return String representing the gateway name (e.g., "PayPal", "Stripe")
     */
    String getGatewayName();
    
    /**
     * Checks if this gateway supports the given payment method.
     * 
     * @param paymentMethod The payment method to check
     * @return true if the payment method is supported by this gateway, false otherwise
     */
    boolean supportsPaymentMethod(PaymentMethod paymentMethod);
}