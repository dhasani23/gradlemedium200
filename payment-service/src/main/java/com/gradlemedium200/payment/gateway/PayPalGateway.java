package com.gradlemedium200.payment.gateway;

import com.gradlemedium200.payment.api.PaymentGateway;
import com.gradlemedium200.payment.config.PayPalConfig;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.model.TransactionStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Implementation of PayPal payment gateway integration.
 * 
 * This class provides the implementation for processing payments through
 * the PayPal payment gateway. It communicates with the PayPal API using
 * configuration from PayPalConfig and handles all aspects of payment
 * processing, verification, and refunds.
 */
@Component
public class PayPalGateway implements PaymentGateway {
    
    private static final Logger logger = LoggerFactory.getLogger(PayPalGateway.class);
    
    /**
     * Name identifier for this gateway
     */
    private static final String GATEWAY_NAME = "PayPal";
    
    /**
     * Configuration for PayPal API
     */
    private final PayPalConfig paypalConfig;
    
    /**
     * Client for making API calls to PayPal
     */
    private final PayPalClient paypalClient;
    
    /**
     * Constructor with required dependencies
     * 
     * @param paypalConfig Configuration for PayPal API
     */
    @Autowired
    public PayPalGateway(PayPalConfig paypalConfig) {
        this.paypalConfig = paypalConfig;
        // Initialize the PayPal client with configuration
        this.paypalClient = new PayPalClient(paypalConfig);
        logger.info("PayPal Gateway initialized with mode: {}", paypalConfig.getMode());
    }
    
    /**
     * Processes a payment through PayPal gateway
     * 
     * @param payment The payment to be processed
     * @param paymentDetails Map containing PayPal-specific payment details such as:
     *                      - payerEmail: Email of the payer
     *                      - payerFirstName: First name of the payer
     *                      - payerLastName: Last name of the payer
     *                      - returnUrl: URL to redirect after payment approval
     *                      - cancelUrl: URL to redirect if payment is cancelled
     * @return A Transaction object containing the results of the payment processing
     * @throws com.gradlemedium200.core.exception.BusinessException if there's an error processing the payment
     */
    @Override
    public Transaction processPayment(Payment payment, Map<String, String> paymentDetails) {
        logger.debug("Processing payment through PayPal: {}", payment);
        
        // Create a new transaction record
        Transaction transaction = new Transaction(payment, GATEWAY_NAME, payment.getAmount());
        
        try {
            // Validate payment method
            if (!supportsPaymentMethod(payment.getPaymentMethod())) {
                transaction.updateStatus(
                    TransactionStatus.FAILED, 
                    "UNSUPPORTED_METHOD", 
                    "Payment method not supported by PayPal gateway"
                );
                return transaction;
            }
            
            // Build API request from payment information
            PayPalRequest paypalRequest = buildApiRequest(payment, paymentDetails);
            
            // Set transaction to PROCESSING status
            transaction.setStatus(TransactionStatus.PROCESSING);
            
            // Make API call to PayPal to process payment
            Map<String, String> apiResponse = paypalClient.processPayment(paypalRequest);
            
            // Update transaction with gateway response
            String responseCode = apiResponse.getOrDefault("responseCode", "UNKNOWN");
            String responseMessage = apiResponse.getOrDefault("message", "No response message");
            String gatewayTransactionId = apiResponse.getOrDefault("transactionId", UUID.randomUUID().toString());
            
            transaction.setGatewayTransactionId(gatewayTransactionId);
            
            // Determine transaction status based on response code
            TransactionStatus status = determineTransactionStatus(responseCode);
            transaction.updateStatus(status, responseCode, responseMessage);
            
            if (status == TransactionStatus.COMPLETED) {
                transaction.setCompletedAt(LocalDateTime.now());
                logger.info("Payment successfully processed through PayPal, transaction ID: {}", 
                           gatewayTransactionId);
            } else {
                logger.warn("Payment processing failed through PayPal, response code: {}", responseCode);
            }
            
        } catch (Exception e) {
            logger.error("Error processing payment through PayPal", e);
            transaction.updateStatus(
                TransactionStatus.FAILED, 
                "PROCESSING_ERROR", 
                "Error processing payment: " + e.getMessage()
            );
        }
        
        return transaction;
    }
    
    /**
     * Verifies a payment transaction with PayPal.
     * 
     * @param transactionId The PayPal-specific transaction ID to verify
     * @return true if the payment is verified as successful, false otherwise
     */
    @Override
    public boolean verifyPayment(String transactionId) {
        logger.debug("Verifying PayPal payment: {}", transactionId);
        
        try {
            // Call PayPal client to verify the transaction
            Map<String, String> verificationResult = paypalClient.verifyTransaction(transactionId);
            
            // Check if verification was successful
            String status = verificationResult.getOrDefault("status", "UNKNOWN");
            boolean verified = "COMPLETED".equals(status) || "SUCCESS".equals(status);
            
            logger.debug("PayPal payment verification result: {} for transaction {}", 
                        verified ? "verified" : "not verified", transactionId);
            
            return verified;
            
        } catch (Exception e) {
            logger.error("Error verifying PayPal payment: {}", transactionId, e);
            return false;
        }
    }
    
    /**
     * Processes a refund for a previous PayPal transaction.
     * 
     * @param originalTransaction The original transaction to be refunded
     * @param amount The amount to refund, which may be partial or full
     * @return A new Transaction object representing the refund transaction
     * @throws com.gradlemedium200.core.exception.BusinessException if the refund cannot be processed
     */
    @Override
    public Transaction refundPayment(Transaction originalTransaction, BigDecimal amount) {
        logger.debug("Processing refund for transaction: {}, amount: {}", 
                     originalTransaction.getGatewayTransactionId(), amount);
        
        // Create a new transaction for the refund
        Transaction refundTransaction = new Transaction(
            originalTransaction.getPayment(),
            GATEWAY_NAME,
            amount.negate()  // Use negative amount to indicate refund
        );
        
        try {
            // Validate original transaction
            if (!GATEWAY_NAME.equals(originalTransaction.getGatewayName())) {
                refundTransaction.updateStatus(
                    TransactionStatus.FAILED,
                    "GATEWAY_MISMATCH",
                    "Original transaction was not processed by PayPal"
                );
                return refundTransaction;
            }
            
            String originalTransactionId = originalTransaction.getGatewayTransactionId();
            if (originalTransactionId == null || originalTransactionId.isEmpty()) {
                refundTransaction.updateStatus(
                    TransactionStatus.FAILED,
                    "MISSING_TRANSACTION_ID",
                    "Original transaction does not have a gateway transaction ID"
                );
                return refundTransaction;
            }
            
            // Set refund transaction to processing status
            refundTransaction.setStatus(TransactionStatus.PROCESSING);
            
            // Call PayPal client to process the refund
            Map<String, String> refundRequest = new HashMap<>();
            refundRequest.put("originalTransactionId", originalTransactionId);
            refundRequest.put("amount", amount.toString());
            refundRequest.put("currency", originalTransaction.getPayment().getCurrency());
            
            Map<String, String> apiResponse = paypalClient.processRefund(refundRequest);
            
            // Update refund transaction with gateway response
            String responseCode = apiResponse.getOrDefault("responseCode", "UNKNOWN");
            String responseMessage = apiResponse.getOrDefault("message", "No response message");
            String refundTransactionId = apiResponse.getOrDefault("refundId", UUID.randomUUID().toString());
            
            refundTransaction.setGatewayTransactionId(refundTransactionId);
            
            // Determine transaction status based on response code
            TransactionStatus status = determineTransactionStatus(responseCode);
            refundTransaction.updateStatus(status, responseCode, responseMessage);
            
            if (status == TransactionStatus.COMPLETED) {
                refundTransaction.setCompletedAt(LocalDateTime.now());
                logger.info("Refund successfully processed through PayPal, refund ID: {}", 
                           refundTransactionId);
            } else {
                logger.warn("Refund processing failed through PayPal, response code: {}", responseCode);
            }
            
        } catch (Exception e) {
            logger.error("Error processing refund through PayPal", e);
            refundTransaction.updateStatus(
                TransactionStatus.FAILED,
                "REFUND_ERROR",
                "Error processing refund: " + e.getMessage()
            );
        }
        
        return refundTransaction;
    }
    
    /**
     * Returns the name of the payment gateway (PayPal)
     * 
     * @return String representing the gateway name
     */
    @Override
    public String getGatewayName() {
        return GATEWAY_NAME;
    }
    
    /**
     * Checks if PayPal supports the given payment method.
     * Currently, PayPal gateway only supports PAYPAL payment method.
     * 
     * @param paymentMethod The payment method to check
     * @return true if the payment method is supported by PayPal, false otherwise
     */
    @Override
    public boolean supportsPaymentMethod(PaymentMethod paymentMethod) {
        return paymentMethod == PaymentMethod.PAYPAL;
        
        // TODO: Extend support for credit and debit cards through PayPal gateway
    }
    
    /**
     * Builds a PayPal API request from payment information
     * 
     * @param payment The payment to be processed
     * @param paymentDetails Map containing PayPal-specific payment details
     * @return PayPalRequest object ready to be sent to PayPal API
     */
    public PayPalRequest buildApiRequest(Payment payment, Map<String, String> paymentDetails) {
        logger.debug("Building PayPal API request for payment: {}", payment.getId());
        
        PayPalRequest request = new PayPalRequest();
        
        // Set payment amount and currency
        request.setAmount(payment.getAmount());
        request.setCurrency(payment.getCurrency());
        
        // Set order reference from payment
        request.setOrderId(payment.getOrderId().toString());
        
        // Set required URLs for PayPal redirect flow
        request.setReturnUrl(paymentDetails.getOrDefault("returnUrl", ""));
        request.setCancelUrl(paymentDetails.getOrDefault("cancelUrl", ""));
        
        // Set payer information if available
        String payerEmail = paymentDetails.get("payerEmail");
        if (payerEmail != null && !payerEmail.isEmpty()) {
            request.setPayerEmail(payerEmail);
            request.setPayerFirstName(paymentDetails.getOrDefault("payerFirstName", ""));
            request.setPayerLastName(paymentDetails.getOrDefault("payerLastName", ""));
        }
        
        // Set intent to capture payment immediately
        request.setIntent("CAPTURE");
        
        // Add item details from payment
        request.setDescription("Payment for Order #" + payment.getOrderId());
        
        // FIXME: Set proper error handling for missing required fields
        
        return request;
    }
    
    /**
     * Determines transaction status based on response code from PayPal
     * 
     * @param responseCode Response code from PayPal API
     * @return Appropriate TransactionStatus based on response code
     */
    private TransactionStatus determineTransactionStatus(String responseCode) {
        if (responseCode == null) {
            return TransactionStatus.FAILED;
        }
        
        // PayPal success response codes typically start with "SUCCESS" or are "00", "0", etc.
        if ("SUCCESS".equals(responseCode) || 
            "COMPLETED".equals(responseCode) || 
            "00".equals(responseCode) || 
            "0".equals(responseCode)) {
            return TransactionStatus.COMPLETED;
        }
        
        // Any other response code indicates a failed transaction
        return TransactionStatus.FAILED;
    }
    
    /**
     * Inner class that represents a PayPal API request.
     * This is used to encapsulate all the parameters needed for PayPal API calls.
     */
    public static class PayPalRequest {
        private BigDecimal amount;
        private String currency;
        private String orderId;
        private String returnUrl;
        private String cancelUrl;
        private String payerEmail;
        private String payerFirstName;
        private String payerLastName;
        private String intent;
        private String description;
        
        // Getters and setters
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public String getCurrency() {
            return currency;
        }
        
        public void setCurrency(String currency) {
            this.currency = currency;
        }
        
        public String getOrderId() {
            return orderId;
        }
        
        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
        
        public String getReturnUrl() {
            return returnUrl;
        }
        
        public void setReturnUrl(String returnUrl) {
            this.returnUrl = returnUrl;
        }
        
        public String getCancelUrl() {
            return cancelUrl;
        }
        
        public void setCancelUrl(String cancelUrl) {
            this.cancelUrl = cancelUrl;
        }
        
        public String getPayerEmail() {
            return payerEmail;
        }
        
        public void setPayerEmail(String payerEmail) {
            this.payerEmail = payerEmail;
        }
        
        public String getPayerFirstName() {
            return payerFirstName;
        }
        
        public void setPayerFirstName(String payerFirstName) {
            this.payerFirstName = payerFirstName;
        }
        
        public String getPayerLastName() {
            return payerLastName;
        }
        
        public void setPayerLastName(String payerLastName) {
            this.payerLastName = payerLastName;
        }
        
        public String getIntent() {
            return intent;
        }
        
        public void setIntent(String intent) {
            this.intent = intent;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
    }
    
    /**
     * Inner class that handles API communication with PayPal.
     * This is a simplified implementation that would need to be replaced
     * with actual PayPal SDK integration in a production environment.
     */
    private class PayPalClient {
        private final PayPalConfig config;
        
        public PayPalClient(PayPalConfig config) {
            this.config = config;
        }
        
        /**
         * Processes a payment through PayPal API
         * 
         * @param request PayPal request with payment details
         * @return API response with transaction details
         */
        public Map<String, String> processPayment(PayPalRequest request) {
            // This is a mock implementation
            // In a real application, this would make HTTP calls to PayPal API
            
            Map<String, String> response = new HashMap<>();
            
            try {
                // Simulate API call delay
                Thread.sleep(500);
                
                // Validate request
                if (request.getAmount() == null || request.getCurrency() == null) {
                    response.put("responseCode", "INVALID_REQUEST");
                    response.put("message", "Missing required fields");
                    return response;
                }
                
                // Generate a mock transaction ID
                String transactionId = "PP-" + UUID.randomUUID().toString();
                response.put("transactionId", transactionId);
                
                // Simulate success response for most cases
                response.put("responseCode", "SUCCESS");
                response.put("message", "Payment processed successfully");
                
                // Add additional response details
                response.put("status", "COMPLETED");
                response.put("paymentId", "PAY-" + UUID.randomUUID().toString());
                
                logger.debug("PayPal mock client processed payment: {}", transactionId);
                
            } catch (Exception e) {
                logger.error("Error in mock PayPal client", e);
                response.put("responseCode", "SYSTEM_ERROR");
                response.put("message", "System error: " + e.getMessage());
            }
            
            return response;
        }
        
        /**
         * Verifies a transaction through PayPal API
         * 
         * @param transactionId PayPal transaction ID to verify
         * @return Verification response
         */
        public Map<String, String> verifyTransaction(String transactionId) {
            // This is a mock implementation
            
            Map<String, String> response = new HashMap<>();
            
            try {
                // Simulate API call delay
                Thread.sleep(300);
                
                response.put("transactionId", transactionId);
                
                // Simple verification logic for mock
                if (transactionId != null && transactionId.startsWith("PP-")) {
                    response.put("status", "COMPLETED");
                    response.put("responseCode", "SUCCESS");
                    response.put("message", "Transaction verified");
                } else {
                    response.put("status", "FAILED");
                    response.put("responseCode", "INVALID_TRANSACTION");
                    response.put("message", "Transaction could not be verified");
                }
                
            } catch (Exception e) {
                logger.error("Error in mock PayPal verification", e);
                response.put("status", "ERROR");
                response.put("responseCode", "SYSTEM_ERROR");
                response.put("message", "System error: " + e.getMessage());
            }
            
            return response;
        }
        
        /**
         * Processes a refund through PayPal API
         * 
         * @param refundRequest Map with refund details
         * @return Refund response
         */
        public Map<String, String> processRefund(Map<String, String> refundRequest) {
            // This is a mock implementation
            
            Map<String, String> response = new HashMap<>();
            
            try {
                // Simulate API call delay
                Thread.sleep(400);
                
                String originalTransactionId = refundRequest.get("originalTransactionId");
                
                if (originalTransactionId == null || !originalTransactionId.startsWith("PP-")) {
                    response.put("responseCode", "INVALID_TRANSACTION");
                    response.put("message", "Original transaction ID is invalid");
                    return response;
                }
                
                // Generate a refund ID
                String refundId = "RF-" + UUID.randomUUID().toString();
                response.put("refundId", refundId);
                response.put("originalTransactionId", originalTransactionId);
                
                // Simulate success for most refunds
                response.put("responseCode", "SUCCESS");
                response.put("message", "Refund processed successfully");
                response.put("status", "COMPLETED");
                
                logger.debug("PayPal mock client processed refund: {} for transaction: {}", 
                            refundId, originalTransactionId);
                
            } catch (Exception e) {
                logger.error("Error in mock PayPal refund processing", e);
                response.put("responseCode", "SYSTEM_ERROR");
                response.put("message", "System error: " + e.getMessage());
            }
            
            return response;
        }
    }
}