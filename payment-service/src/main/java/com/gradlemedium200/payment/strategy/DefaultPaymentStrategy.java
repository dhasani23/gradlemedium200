package com.gradlemedium200.payment.strategy;

import com.gradlemedium200.payment.api.PaymentGateway;
import com.gradlemedium200.payment.api.PaymentStrategy;
import com.gradlemedium200.payment.factory.GatewayFactory;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.TransactionStatus;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Default implementation of payment strategy using standard processing approach.
 * This strategy supports the most common payment methods and applies standard
 * validation and processing logic.
 */
public class DefaultPaymentStrategy implements PaymentStrategy {
    
    private static final Logger LOGGER = Logger.getLogger(DefaultPaymentStrategy.class.getName());
    
    // List of payment methods supported by this strategy
    private static final List<PaymentMethod> SUPPORTED_PAYMENT_METHODS = Arrays.asList(
            PaymentMethod.CREDIT_CARD,
            PaymentMethod.DEBIT_CARD,
            PaymentMethod.BANK_TRANSFER
    );
    
    private final GatewayFactory gatewayFactory;

    /**
     * Constructor for DefaultPaymentStrategy
     * 
     * @param gatewayFactory Factory for getting appropriate payment gateways
     */
    public DefaultPaymentStrategy(GatewayFactory gatewayFactory) {
        if (gatewayFactory == null) {
            throw new IllegalArgumentException("GatewayFactory cannot be null");
        }
        this.gatewayFactory = gatewayFactory;
    }

    /**
     * Executes the payment strategy and returns the resulting transaction.
     * This implementation follows these steps:
     * 1. Validate payment data
     * 2. Select appropriate payment gateway
     * 3. Process payment through gateway
     * 4. Handle gateway response
     * 5. Return transaction
     *
     * @param payment Payment to be processed
     * @param paymentDetails Additional details needed for payment processing
     * @return Transaction The resulting transaction after processing
     * @throws IllegalArgumentException if payment or details are invalid
     */
    @Override
    public Transaction execute(Payment payment, Map<String, String> paymentDetails) {
        // Validate inputs
        validatePaymentData(payment, paymentDetails);
        
        // Log payment attempt
        LOGGER.info("Processing payment with ID: " + payment.getId());
        
        try {
            // Get appropriate gateway for this payment method
            PaymentGateway gateway = gatewayFactory.getGatewayForPaymentMethod(payment.getPaymentMethod());
            
            if (gateway == null) {
                LOGGER.severe("No gateway available for payment method: " + payment.getPaymentMethod());
                throw new IllegalStateException("No gateway available for payment method: " + payment.getPaymentMethod());
            }
            
            // Pre-process payment data if needed
            preProcessPayment(payment, paymentDetails);
            
            // Process the payment through the gateway
            Transaction transaction = gateway.processPayment(payment, paymentDetails);
            
            // Post-process transaction
            return postProcessTransaction(transaction);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Payment processing failed", e);
            
            // Create and return a failed transaction
            // FIXME: Standardize error handling across all payment strategies
            return createFailedTransaction(payment, e.getMessage());
        }
    }

    /**
     * Checks if this strategy supports the given payment method
     * 
     * @param paymentMethod The payment method to check
     * @return boolean indicating if the payment method is supported
     */
    @Override
    public boolean supportsPaymentMethod(PaymentMethod paymentMethod) {
        return SUPPORTED_PAYMENT_METHODS.contains(paymentMethod);
    }
    
    /**
     * Validates the payment data before processing
     * 
     * @param payment The payment to validate
     * @param paymentDetails Additional payment details
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePaymentData(Payment payment, Map<String, String> paymentDetails) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        
        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        if (!supportsPaymentMethod(payment.getPaymentMethod())) {
            throw new IllegalArgumentException("Payment method not supported: " + payment.getPaymentMethod());
        }
        
        if (paymentDetails == null || paymentDetails.isEmpty()) {
            throw new IllegalArgumentException("Payment details cannot be null or empty");
        }
        
        // Validate specific details based on payment method
        switch (payment.getPaymentMethod()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                validateCardPaymentDetails(paymentDetails);
                break;
            case BANK_TRANSFER:
                validateBankTransferDetails(paymentDetails);
                break;
            default:
                // No additional validation for other methods
                break;
        }
    }
    
    /**
     * Validates credit/debit card payment details
     * 
     * @param paymentDetails Card payment details
     * @throws IllegalArgumentException if required fields are missing
     */
    private void validateCardPaymentDetails(Map<String, String> paymentDetails) {
        String[] requiredFields = {"cardNumber", "expiryDate", "cvv", "cardholderName"};
        
        for (String field : requiredFields) {
            if (!paymentDetails.containsKey(field) || paymentDetails.get(field).trim().isEmpty()) {
                throw new IllegalArgumentException("Required field missing: " + field);
            }
        }
        
        // TODO: Implement more sophisticated card validation (Luhn algorithm, etc.)
    }
    
    /**
     * Validates bank transfer payment details
     * 
     * @param paymentDetails Bank transfer details
     * @throws IllegalArgumentException if required fields are missing
     */
    private void validateBankTransferDetails(Map<String, String> paymentDetails) {
        String[] requiredFields = {"accountNumber", "routingNumber", "accountName"};
        
        for (String field : requiredFields) {
            if (!paymentDetails.containsKey(field) || paymentDetails.get(field).trim().isEmpty()) {
                throw new IllegalArgumentException("Required field missing: " + field);
            }
        }
    }
    
    /**
     * Pre-processes payment before sending to gateway
     * 
     * @param payment The payment to pre-process
     * @param paymentDetails Payment details
     */
    private void preProcessPayment(Payment payment, Map<String, String> paymentDetails) {
        // Apply any business rules before passing to gateway
        // For example: fraud detection, discount application, etc.
        
        // TODO: Implement fraud detection system integration
        
        LOGGER.fine("Payment pre-processing complete for payment ID: " + payment.getId());
    }
    
    /**
     * Post-processes the transaction after gateway processing
     * 
     * @param transaction The transaction to post-process
     * @return The processed transaction
     */
    private Transaction postProcessTransaction(Transaction transaction) {
        // Apply any post-processing business logic
        // For example: notifications, loyalty points, etc.
        
        LOGGER.fine("Transaction post-processing complete for transaction ID: " + transaction.getId());
        return transaction;
    }
    
    /**
     * Creates a failed transaction when payment processing fails
     * 
     * @param payment The original payment
     * @param errorMessage The error message
     * @return A transaction with failed status
     */
    private Transaction createFailedTransaction(Payment payment, String errorMessage) {
        Transaction transaction = new Transaction(payment, "ERROR", payment.getAmount());
        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setResponseCode("INTERNAL_ERROR");
        transaction.setResponseMessage(errorMessage);
        return transaction;
    }
}