package com.gradlemedium200.payment.api;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.PaymentMethod;

import java.util.Map;

/**
 * Strategy interface for implementing different payment processing strategies.
 * 
 * Implementations of this interface provide different approaches to processing
 * payments, such as standard processing, retry logic, batch processing, etc.
 * This is part of the Strategy pattern implementation for payment processing.
 *
 * @since 1.0
 */
public interface PaymentStrategy {

    /**
     * Executes the payment strategy and returns the resulting transaction.
     *
     * This method processes the payment according to the strategy's specific
     * algorithm, using the provided payment details to complete the transaction.
     *
     * @param payment The payment to be processed
     * @param paymentDetails Map containing payment method specific details (e.g., card number, 
     *                       expiration date, CVV for credit cards, or account details for bank transfers)
     * @return The processed transaction object containing the result of the payment operation
     * @throws IllegalArgumentException If the payment details are invalid or incomplete
     * @throws PaymentProcessingException If there is an error during payment processing
     * 
     * @see Transaction
     * @see Payment
     */
    Transaction execute(Payment payment, Map<String, String> paymentDetails);

    /**
     * Checks if this strategy supports the given payment method.
     *
     * This method allows clients to determine if a particular strategy
     * can be used for a specific payment method before attempting to process
     * a payment.
     *
     * @param paymentMethod The payment method to check for support
     * @return true if this strategy supports the payment method, false otherwise
     * 
     * @see PaymentMethod
     */
    boolean supportsPaymentMethod(PaymentMethod paymentMethod);
}