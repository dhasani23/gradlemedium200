package com.gradlemedium200.payment.service;

import com.gradlemedium200.payment.api.PaymentGateway;
import com.gradlemedium200.payment.api.PaymentProcessor;
import com.gradlemedium200.payment.factory.GatewayFactory;
import com.gradlemedium200.payment.factory.PaymentStrategyFactory;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.TransactionStatus;
import com.gradlemedium200.payment.model.PaymentMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Implementation of payment processor that handles the core payment processing logic.
 * 
 * This class is responsible for orchestrating the payment processing flow by delegating
 * to the appropriate payment gateway based on the payment method. It leverages the
 * GatewayFactory to obtain the correct gateway implementation and applies the appropriate
 * payment strategy based on payment details.
 */
@Service
public class PaymentProcessorImpl implements PaymentProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentProcessorImpl.class);
    
    /**
     * Factory for creating payment gateways
     */
    private final GatewayFactory gatewayFactory;
    
    /**
     * Factory for creating payment strategies
     */
    private final PaymentStrategyFactory strategyFactory;
    
    /**
     * Constructor with required dependencies.
     *
     * @param gatewayFactory Factory for creating payment gateways
     * @param strategyFactory Factory for creating payment strategies
     */
    @Autowired
    public PaymentProcessorImpl(GatewayFactory gatewayFactory, PaymentStrategyFactory strategyFactory) {
        this.gatewayFactory = Objects.requireNonNull(gatewayFactory, "GatewayFactory cannot be null");
        this.strategyFactory = Objects.requireNonNull(strategyFactory, "PaymentStrategyFactory cannot be null");
    }
    
    /**
     * Processes a payment using the appropriate strategy and gateway.
     * 
     * This method determines the appropriate payment gateway based on the payment method,
     * applies a suitable payment strategy, and delegates the actual payment processing
     * to the gateway.
     *
     * @param payment The payment to be processed
     * @param paymentDetails Additional details required for processing the payment
     * @return Transaction object representing the processed payment
     * @throws IllegalArgumentException if payment is null or has invalid data
     * @throws PaymentProcessingException if the payment processing fails
     */
    @Override
    public Transaction processPayment(Payment payment, Map<String, String> paymentDetails) {
        // Input validation
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        // Log the payment processing attempt
        logger.info("Processing payment of {} {} for order {}",
                payment.getAmount(), payment.getCurrency(), payment.getOrderId());
        logger.debug("Payment details: {}", payment);
        
        try {
            // Determine the appropriate gateway
            PaymentGateway gateway = selectPaymentGateway(payment);
            
            if (gateway == null) {
                logger.error("No suitable payment gateway found for method: {}", payment.getPaymentMethod());
                throw new PaymentProcessingException("No suitable payment gateway available for " 
                        + payment.getPaymentMethod());
            }
            
            // Process the payment through the selected gateway
            logger.debug("Selected payment gateway: {}", gateway.getGatewayName());
            
            // Here we would typically determine if we need a special strategy
            // For now, we'll just process directly through the gateway
            // boolean shouldRetry = determineIfRetryShouldBeEnabled(payment, paymentDetails);
            // PaymentStrategy strategy = strategyFactory.getStrategyForPayment(payment, shouldRetry);
            
            // Delegate to the gateway for actual processing
            Transaction transaction = gateway.processPayment(payment, paymentDetails);
            
            // Log the transaction result
            if (transaction.isSuccessful()) {
                logger.info("Payment processed successfully: transaction ID {}", transaction.getId());
            } else {
                logger.warn("Payment processing did not complete successfully: {}, {}",
                        transaction.getResponseCode(), transaction.getResponseMessage());
            }
            
            return transaction;
            
        } catch (Exception e) {
            logger.error("Error processing payment: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Failed to process payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verifies a payment with the appropriate gateway.
     * 
     * @param transaction The transaction to verify
     * @return true if the payment is verified successfully, false otherwise
     * @throws IllegalArgumentException if transaction is null or missing required data
     * @throws PaymentVerificationException if the verification process fails
     */
    @Override
    public boolean verifyPayment(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        
        if (transaction.getGatewayTransactionId() == null || transaction.getGatewayTransactionId().isEmpty()) {
            throw new IllegalArgumentException("Gateway transaction ID is required for verification");
        }
        
        logger.info("Verifying payment transaction: {}", transaction.getId());
        
        try {
            // Get the appropriate gateway by name
            String gatewayName = transaction.getGatewayName();
            PaymentGateway gateway = gatewayFactory.getGatewayByName(gatewayName);
            
            if (gateway == null) {
                logger.error("Payment gateway not found for name: {}", gatewayName);
                return false;
            }
            
            // Verify the payment with the gateway
            boolean isVerified = gateway.verifyPayment(transaction.getGatewayTransactionId());
            
            if (isVerified) {
                logger.info("Payment verification successful for transaction: {}", transaction.getId());
            } else {
                logger.warn("Payment verification failed for transaction: {}", transaction.getId());
            }
            
            return isVerified;
        } catch (Exception e) {
            logger.error("Error verifying payment: {}", e.getMessage(), e);
            throw new PaymentVerificationException("Failed to verify payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Refunds a payment through the appropriate gateway.
     * 
     * @param transaction The original transaction to be refunded
     * @param amount The amount to refund, which may be less than or equal to the original payment amount
     * @return Transaction object representing the refund transaction
     * @throws IllegalArgumentException if transaction is null or amount is invalid
     * @throws RefundProcessingException if the refund processing fails
     */
    @Override
    public Transaction refundPayment(Transaction transaction, BigDecimal amount) {
        // Input validation
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive");
        }
        
        if (transaction.getAmount() != null && amount.compareTo(transaction.getAmount()) > 0) {
            throw new IllegalArgumentException("Refund amount cannot exceed the original payment amount");
        }
        
        logger.info("Processing refund of {} for transaction {}", 
                amount, transaction.getId());
        
        try {
            // Get the appropriate gateway by name
            String gatewayName = transaction.getGatewayName();
            PaymentGateway gateway = gatewayFactory.getGatewayByName(gatewayName);
            
            if (gateway == null) {
                logger.error("Payment gateway not found for name: {}", gatewayName);
                throw new RefundProcessingException("Payment gateway not found: " + gatewayName);
            }
            
            // Check if the transaction is eligible for refund
            if (transaction.getStatus() != TransactionStatus.COMPLETED) {
                logger.error("Cannot refund a transaction that is not in COMPLETED state: {}", transaction.getStatus());
                throw new RefundProcessingException("Transaction is not eligible for refund");
            }
            
            // Process the refund
            Transaction refundTransaction = gateway.refundPayment(transaction, amount);
            
            logger.info("Refund processed: transaction ID {}", refundTransaction.getId());
            return refundTransaction;
            
        } catch (Exception e) {
            logger.error("Error processing refund: {}", e.getMessage(), e);
            throw new RefundProcessingException("Failed to process refund: " + e.getMessage(), e);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isGatewayAvailable(String gatewayName) {
        if (gatewayName == null || gatewayName.isEmpty()) {
            return false;
        }
        
        return gatewayFactory.hasGateway(gatewayName);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, String> getSupportedPaymentMethods() {
        Map<String, String> supportedMethods = new HashMap<>();
        
        // Get all gateways and aggregate their supported payment methods
        Map<String, PaymentGateway> gateways = gatewayFactory.getAllGateways();
        
        for (PaymentMethod method : PaymentMethod.values()) {
            // Check if any gateway supports this payment method
            boolean isSupported = gateways.values().stream()
                    .anyMatch(gateway -> gateway.supportsPaymentMethod(method));
            
            if (isSupported) {
                supportedMethods.put(method.name(), method.toString());
            }
        }
        
        return supportedMethods;
    }
    
    /**
     * Selects the appropriate payment gateway for a given payment.
     * 
     * @param payment The payment to be processed
     * @return The selected payment gateway, or null if no suitable gateway is found
     */
    private PaymentGateway selectPaymentGateway(Payment payment) {
        PaymentMethod paymentMethod = payment.getPaymentMethod();
        return gatewayFactory.getGatewayForPaymentMethod(paymentMethod);
    }
    
    // Exception classes
    
    /**
     * Exception thrown when payment processing fails.
     */
    public static class PaymentProcessingException extends RuntimeException {
        public PaymentProcessingException(String message) {
            super(message);
        }
        
        public PaymentProcessingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Exception thrown when payment verification fails.
     */
    public static class PaymentVerificationException extends RuntimeException {
        public PaymentVerificationException(String message) {
            super(message);
        }
        
        public PaymentVerificationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Exception thrown when refund processing fails.
     */
    public static class RefundProcessingException extends RuntimeException {
        public RefundProcessingException(String message) {
            super(message);
        }
        
        public RefundProcessingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    // TODO: Add support for asynchronous payment processing
    // TODO: Implement retry mechanism for failed payments
    // TODO: Add support for payment processing hooks (pre/post processing)
    
    // FIXME: Improve error handling for gateway communication issues
    // FIXME: Enhance validation for payment details based on payment method
}