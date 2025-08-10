package com.gradlemedium200.payment.api;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.dto.PaymentRequest;
import com.gradlemedium200.payment.dto.PaymentResponse;
import com.gradlemedium200.payment.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * PaymentService interface provides methods for handling payment operations.
 * This is the main service interface for all payment related functionality.
 * 
 * @since 1.0
 */
public interface PaymentService {
    
    /**
     * Processes a payment request and returns a response with payment details.
     * 
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the result of the payment processing
     * @throws IllegalArgumentException if the payment request is invalid
     */
    PaymentResponse processPayment(PaymentRequest request);
    
    /**
     * Processes a payment request from the web API and returns a response with payment details.
     * 
     * @param request The payment request from the web API containing payment details
     * @return Object with the result of the payment processing
     * @throws IllegalArgumentException if the payment request is invalid
     */
    Object processPayment(Object request);
    
    /**
     * Gets the current status of a payment based on payment ID.
     * 
     * @param paymentId The unique identifier of the payment
     * @return PaymentResponse object containing the current payment status
     * @throws IllegalArgumentException if payment ID is null
     * @throws PaymentNotFoundException if no payment is found with the given ID
     */
    PaymentResponse getPaymentStatus(Long paymentId);
    
    /**
     * Gets the current status of a payment based on payment ID string.
     * 
     * @param paymentId The string identifier of the payment
     * @return Object containing the current payment status
     * @throws IllegalArgumentException if payment ID is null
     * @throws PaymentNotFoundException if no payment is found with the given ID
     */
    Object getPaymentStatus(String paymentId);
    
    /**
     * Processes a refund for a payment.
     * 
     * @param paymentId The unique identifier of the payment to refund
     * @param amount The amount to refund, must be less than or equal to the original payment amount
     * @return PaymentResponse object with the result of the refund processing
     * @throws IllegalArgumentException if payment ID is null or amount is invalid
     * @throws PaymentNotFoundException if no payment is found with the given ID
     */
    PaymentResponse refundPayment(Long paymentId, BigDecimal amount);
    
    /**
     * Processes a refund for a payment using string identifier.
     * 
     * @param paymentId The string identifier of the payment to refund
     * @param amount The amount to refund, must be less than or equal to the original payment amount
     * @return Object with the result of the refund processing
     * @throws IllegalArgumentException if payment ID is null or amount is invalid
     * @throws PaymentNotFoundException if no payment is found with the given ID
     */
    Object refundPayment(String paymentId, BigDecimal amount);
    
    /**
     * Retrieves all payments associated with a specific order.
     * 
     * @param orderId The unique identifier of the order
     * @return List of Payment objects associated with the order
     * @throws IllegalArgumentException if order ID is null
     */
    List<Payment> getPaymentsByOrderId(Long orderId);
    
    /**
     * Verifies a payment using payment ID and transaction ID.
     * 
     * @param paymentId The payment ID to verify
     * @param transactionId The transaction ID for verification
     * @return true if the payment is verified, false otherwise
     */
    boolean verifyPayment(String paymentId, String transactionId);
    
    /**
     * Gets available payment methods for a user.
     * 
     * @param userId The user ID to get payment methods for
     * @return List of available payment methods
     */
    List<Map<String, Object>> getAvailablePaymentMethods(Long userId);
    
    // TODO: Add method for retrieving payment analytics
    
    // TODO: Implement pagination support for payment retrieval methods
    
    // FIXME: Consider adding proper transaction handling for payment operations
}