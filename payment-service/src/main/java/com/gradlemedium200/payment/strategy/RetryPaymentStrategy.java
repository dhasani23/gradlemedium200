package com.gradlemedium200.payment.strategy;

import com.gradlemedium200.payment.api.PaymentGateway;
import com.gradlemedium200.payment.api.PaymentStrategy;
import com.gradlemedium200.payment.config.PaymentConfig;
import com.gradlemedium200.payment.factory.GatewayFactory;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.TransactionStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Payment strategy that implements retry logic for failed payments.
 * 
 * This strategy will automatically retry failed payment attempts a configurable
 * number of times with a delay between attempts. It's particularly useful for
 * handling transient gateway failures or network issues.
 * 
 * @see PaymentStrategy
 * @see Transaction
 */
@Component
public class RetryPaymentStrategy implements PaymentStrategy {
    
    private static final Logger logger = LoggerFactory.getLogger(RetryPaymentStrategy.class);
    
    /**
     * List of payment methods supported by this strategy
     */
    private static final List<PaymentMethod> SUPPORTED_PAYMENT_METHODS = Arrays.asList(
            PaymentMethod.CREDIT_CARD,
            PaymentMethod.DEBIT_CARD,
            PaymentMethod.PAYPAL
    );
    
    /**
     * Factory for getting appropriate payment gateways
     */
    private final GatewayFactory gatewayFactory;
    
    /**
     * Payment service configuration
     */
    private final PaymentConfig paymentConfig;
    
    /**
     * Constructor with required dependencies
     * 
     * @param gatewayFactory Factory for getting appropriate payment gateways
     * @param paymentConfig Payment service configuration
     */
    @Autowired
    public RetryPaymentStrategy(GatewayFactory gatewayFactory, PaymentConfig paymentConfig) {
        if (gatewayFactory == null) {
            throw new IllegalArgumentException("GatewayFactory cannot be null");
        }
        if (paymentConfig == null) {
            throw new IllegalArgumentException("PaymentConfig cannot be null");
        }
        this.gatewayFactory = gatewayFactory;
        this.paymentConfig = paymentConfig;
    }
    
    /**
     * Executes the payment with retry logic and returns the resulting transaction.
     * If the initial payment fails, this method will retry the payment according to
     * the configured retry count and delay between attempts.
     *
     * @param payment The payment to be processed
     * @param paymentDetails Map containing payment method specific details
     * @return The processed transaction object
     * @throws IllegalArgumentException If the payment details are invalid or incomplete
     */
    @Override
    public Transaction execute(Payment payment, Map<String, String> paymentDetails) {
        // Validate inputs
        validatePaymentData(payment, paymentDetails);
        
        logger.info("Processing payment with ID: {} using retry strategy", payment.getId());
        
        try {
            // Get appropriate gateway for this payment method
            PaymentGateway gateway = gatewayFactory.getGatewayForPaymentMethod(payment.getPaymentMethod());
            
            if (gateway == null) {
                logger.error("No gateway available for payment method: {}", payment.getPaymentMethod());
                throw new IllegalStateException("No gateway available for payment method: " + payment.getPaymentMethod());
            }
            
            // Initial attempt
            Transaction transaction = gateway.processPayment(payment, paymentDetails);
            
            // If successful, return the transaction
            if (transaction.getStatus().isSuccessful()) {
                logger.info("Payment succeeded on first attempt for payment ID: {}", payment.getId());
                return transaction;
            }
            
            // If not successful and retries are enabled, try again
            if (paymentConfig.isRetryEnabled() && needsRetry(transaction)) {
                logger.info("Initial payment attempt failed, will retry up to {} times", 
                         paymentConfig.getRetryCount());
                
                return retryPayment(payment, paymentDetails, gateway, paymentConfig.getRetryCount());
            }
            
            // No retries or retries not needed
            logger.info("Payment failed and no retries performed for payment ID: {}", payment.getId());
            return transaction;
            
        } catch (Exception e) {
            logger.error("Payment processing failed", e);
            
            // Create and return a failed transaction
            return createFailedTransaction(payment, e.getMessage());
        }
    }
    
    /**
     * Checks if this strategy supports the given payment method.
     *
     * @param paymentMethod The payment method to check for support
     * @return true if this strategy supports the payment method, false otherwise
     */
    @Override
    public boolean supportsPaymentMethod(PaymentMethod paymentMethod) {
        return SUPPORTED_PAYMENT_METHODS.contains(paymentMethod);
    }
    
    /**
     * Internal method to handle payment retry logic.
     * This method will retry the payment processing up to the specified number of times
     * with a configurable delay between attempts.
     *
     * @param payment The payment to retry
     * @param paymentDetails Map containing payment method specific details
     * @param gateway The payment gateway to use
     * @param retryCount Number of retry attempts remaining
     * @return The final transaction after all retry attempts
     */
    protected Transaction retryPayment(Payment payment, Map<String, String> paymentDetails, 
                                     PaymentGateway gateway, int retryCount) {
        Transaction transaction = null;
        boolean success = false;
        int attempt = 1;
        
        while (!success && attempt <= retryCount) {
            // Wait before retrying
            try {
                long delayMs = paymentConfig.getRetryDelayMs();
                logger.debug("Waiting {} ms before retry attempt {}", delayMs, attempt);
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                logger.warn("Retry delay interrupted", e);
                Thread.currentThread().interrupt();
                break;
            }
            
            // Try again
            logger.info("Retry attempt {} of {} for payment ID: {}", 
                     attempt, retryCount, payment.getId());
            
            try {
                transaction = gateway.processPayment(payment, paymentDetails);
                success = transaction.getStatus().isSuccessful();
                
                if (success) {
                    logger.info("Payment succeeded on retry attempt {} for payment ID: {}", 
                             attempt, payment.getId());
                    return transaction;
                } else {
                    logger.warn("Retry attempt {} failed for payment ID: {}", 
                             attempt, payment.getId());
                }
            } catch (Exception e) {
                logger.error("Error during retry attempt {}", attempt, e);
                
                // Create a failed transaction for this attempt
                transaction = createFailedTransaction(payment, 
                    "Retry attempt " + attempt + " failed: " + e.getMessage());
            }
            
            attempt++;
        }
        
        // Return the last transaction, which contains the final status
        logger.info("All retry attempts exhausted for payment ID: {}", payment.getId());
        return transaction;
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
        
        if (payment.getAmount() == null || payment.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        
        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        if (!supportsPaymentMethod(payment.getPaymentMethod())) {
            throw new IllegalArgumentException("Payment method not supported by this strategy: " + payment.getPaymentMethod());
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
            case PAYPAL:
                validatePayPalDetails(paymentDetails);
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
                throw new IllegalArgumentException("Required card payment field missing: " + field);
            }
        }
        
        // TODO: Implement more sophisticated card validation (Luhn algorithm, etc.)
    }
    
    /**
     * Validates PayPal payment details
     * 
     * @param paymentDetails PayPal details
     * @throws IllegalArgumentException if required fields are missing
     */
    private void validatePayPalDetails(Map<String, String> paymentDetails) {
        String[] requiredFields = {"paypalEmail", "token"};
        
        for (String field : requiredFields) {
            if (!paymentDetails.containsKey(field) || paymentDetails.get(field).trim().isEmpty()) {
                throw new IllegalArgumentException("Required PayPal field missing: " + field);
            }
        }
        
        // FIXME: Add validation for PayPal token format
    }
    
    /**
     * Determines if a transaction should be retried based on its status and error codes.
     * Not all failed transactions should be retried.
     * 
     * @param transaction The transaction to check
     * @return true if the transaction should be retried, false otherwise
     */
    private boolean needsRetry(Transaction transaction) {
        if (transaction == null) {
            return false;
        }
        
        // Don't retry successful transactions
        if (transaction.getStatus().isSuccessful()) {
            return false;
        }
        
        // Don't retry if the transaction reached a terminal state other than FAILED
        if (transaction.getStatus().isTerminal() && transaction.getStatus() != TransactionStatus.FAILED) {
            return false;
        }
        
        // Check specific response codes that should not be retried
        String responseCode = transaction.getResponseCode();
        
        // FIXME: This is a simplified implementation
        // A more comprehensive approach would use a list of non-retryable error codes
        if (responseCode != null) {
            // Don't retry permanent errors (e.g., invalid card, insufficient funds)
            // These are examples and should be adjusted based on actual gateway error codes
            if (responseCode.equals("INVALID_CARD") || 
                responseCode.equals("INSUFFICIENT_FUNDS") ||
                responseCode.equals("CARD_DECLINED")) {
                logger.info("Not retrying payment with non-retryable error code: {}", responseCode);
                return false;
            }
        }
        
        // Default to retry
        return true;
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