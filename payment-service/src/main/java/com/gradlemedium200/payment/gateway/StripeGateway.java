package com.gradlemedium200.payment.gateway;

import com.gradlemedium200.payment.api.PaymentGateway;
import com.gradlemedium200.payment.config.StripeConfig;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Implementation of Stripe payment gateway integration.
 * 
 * This class provides the implementation for processing payments through
 * the Stripe payment gateway. It communicates with the Stripe API using
 * configuration from StripeConfig and handles all aspects of payment
 * processing, verification, and refunds.
 */
@Component
public class StripeGateway implements PaymentGateway {
    
    private static final Logger logger = LoggerFactory.getLogger(StripeGateway.class);
    
    /**
     * Name identifier for this gateway
     */
    private static final String GATEWAY_NAME = "Stripe";
    
    /**
     * Configuration for Stripe API
     */
    private final StripeConfig stripeConfig;
    
    /**
     * Client for making API calls to Stripe
     */
    private final StripeClient stripeClient;
    
    /**
     * List of payment methods supported by Stripe
     */
    private static final List<PaymentMethod> SUPPORTED_PAYMENT_METHODS = 
        Arrays.asList(PaymentMethod.CREDIT_CARD, PaymentMethod.DEBIT_CARD);
    
    /**
     * Constructor with required dependencies
     * 
     * @param stripeConfig Configuration for Stripe API
     */
    @Autowired
    public StripeGateway(StripeConfig stripeConfig) {
        this.stripeConfig = stripeConfig;
        // Initialize the Stripe client with configuration
        this.stripeClient = new StripeClient(stripeConfig);
        logger.info("Stripe Gateway initialized with API key ending with: {}", 
                   maskApiKey(stripeConfig.getApiKey()));
    }
    
    /**
     * Processes a payment through Stripe gateway
     * 
     * @param payment The payment to be processed
     * @param paymentDetails Map containing Stripe-specific payment details such as:
     *                      - token: Stripe token representing payment method
     *                      - cardNumber: Credit/debit card number (should be tokenized in production)
     *                      - expiryMonth: Card expiry month
     *                      - expiryYear: Card expiry year
     *                      - cvc: Card verification code
     *                      - cardHolderName: Name of the cardholder
     * @return A Transaction object containing the results of the payment processing
     * @throws com.gradlemedium200.core.exception.BusinessException if there's an error processing the payment
     */
    @Override
    public Transaction processPayment(Payment payment, Map<String, String> paymentDetails) {
        logger.debug("Processing payment through Stripe: {}", payment);
        
        // Create a new transaction record
        Transaction transaction = new Transaction(payment, GATEWAY_NAME, payment.getAmount());
        
        try {
            // Validate payment method
            if (!supportsPaymentMethod(payment.getPaymentMethod())) {
                transaction.updateStatus(
                    TransactionStatus.FAILED, 
                    "UNSUPPORTED_METHOD", 
                    "Payment method not supported by Stripe gateway"
                );
                return transaction;
            }
            
            // Build Stripe charge request from payment information
            ChargeRequest chargeRequest = createStripeChargeRequest(payment, paymentDetails);
            
            // Set transaction to PROCESSING status
            transaction.setStatus(TransactionStatus.PROCESSING);
            
            // Make API call to Stripe to process payment
            Map<String, String> apiResponse = stripeClient.createCharge(chargeRequest);
            
            // Update transaction with gateway response
            String responseCode = apiResponse.getOrDefault("responseCode", "UNKNOWN");
            String responseMessage = apiResponse.getOrDefault("message", "No response message");
            String gatewayTransactionId = apiResponse.getOrDefault("chargeId", UUID.randomUUID().toString());
            
            transaction.setGatewayTransactionId(gatewayTransactionId);
            
            // Determine transaction status based on response code
            TransactionStatus status = determineTransactionStatus(responseCode);
            transaction.updateStatus(status, responseCode, responseMessage);
            
            if (status == TransactionStatus.COMPLETED) {
                transaction.setCompletedAt(LocalDateTime.now());
                logger.info("Payment successfully processed through Stripe, charge ID: {}", 
                           gatewayTransactionId);
            } else {
                logger.warn("Payment processing failed through Stripe, response code: {}", responseCode);
            }
            
        } catch (Exception e) {
            logger.error("Error processing payment through Stripe", e);
            transaction.updateStatus(
                TransactionStatus.FAILED, 
                "PROCESSING_ERROR", 
                "Error processing payment: " + e.getMessage()
            );
        }
        
        return transaction;
    }
    
    /**
     * Verifies a payment transaction with Stripe.
     * 
     * @param transactionId The Stripe-specific charge ID to verify
     * @return true if the payment is verified as successful, false otherwise
     */
    @Override
    public boolean verifyPayment(String transactionId) {
        logger.debug("Verifying Stripe payment: {}", transactionId);
        
        try {
            // Call Stripe client to verify the transaction
            Map<String, String> verificationResult = stripeClient.retrieveCharge(transactionId);
            
            // Check if verification was successful
            String status = verificationResult.getOrDefault("status", "UNKNOWN");
            boolean verified = "succeeded".equals(status) || "paid".equals(status);
            
            logger.debug("Stripe payment verification result: {} for transaction {}", 
                        verified ? "verified" : "not verified", transactionId);
            
            return verified;
            
        } catch (Exception e) {
            logger.error("Error verifying Stripe payment: {}", transactionId, e);
            return false;
        }
    }
    
    /**
     * Processes a refund for a previous Stripe transaction.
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
                    "Original transaction was not processed by Stripe"
                );
                return refundTransaction;
            }
            
            String originalChargeId = originalTransaction.getGatewayTransactionId();
            if (originalChargeId == null || originalChargeId.isEmpty()) {
                refundTransaction.updateStatus(
                    TransactionStatus.FAILED,
                    "MISSING_TRANSACTION_ID",
                    "Original transaction does not have a gateway transaction ID"
                );
                return refundTransaction;
            }
            
            // Set refund transaction to processing status
            refundTransaction.setStatus(TransactionStatus.PROCESSING);
            
            // Call Stripe client to process the refund
            Map<String, String> refundRequest = new HashMap<>();
            refundRequest.put("chargeId", originalChargeId);
            refundRequest.put("amount", amount.toString());
            refundRequest.put("currency", originalTransaction.getPayment().getCurrency());
            refundRequest.put("reason", "requested_by_customer");
            
            Map<String, String> apiResponse = stripeClient.createRefund(refundRequest);
            
            // Update refund transaction with gateway response
            String responseCode = apiResponse.getOrDefault("responseCode", "UNKNOWN");
            String responseMessage = apiResponse.getOrDefault("message", "No response message");
            String refundId = apiResponse.getOrDefault("refundId", UUID.randomUUID().toString());
            
            refundTransaction.setGatewayTransactionId(refundId);
            
            // Determine transaction status based on response code
            TransactionStatus status = determineTransactionStatus(responseCode);
            refundTransaction.updateStatus(status, responseCode, responseMessage);
            
            if (status == TransactionStatus.COMPLETED) {
                refundTransaction.setCompletedAt(LocalDateTime.now());
                logger.info("Refund successfully processed through Stripe, refund ID: {}", 
                           refundId);
            } else {
                logger.warn("Refund processing failed through Stripe, response code: {}", responseCode);
            }
            
        } catch (Exception e) {
            logger.error("Error processing refund through Stripe", e);
            refundTransaction.updateStatus(
                TransactionStatus.FAILED,
                "REFUND_ERROR",
                "Error processing refund: " + e.getMessage()
            );
        }
        
        return refundTransaction;
    }
    
    /**
     * Returns the name of the payment gateway (Stripe)
     * 
     * @return String representing the gateway name
     */
    @Override
    public String getGatewayName() {
        return GATEWAY_NAME;
    }
    
    /**
     * Checks if Stripe supports the given payment method.
     * Currently, Stripe gateway supports CREDIT_CARD and DEBIT_CARD payment methods.
     * 
     * @param paymentMethod The payment method to check
     * @return true if the payment method is supported by Stripe, false otherwise
     */
    @Override
    public boolean supportsPaymentMethod(PaymentMethod paymentMethod) {
        return SUPPORTED_PAYMENT_METHODS.contains(paymentMethod);
    }
    
    /**
     * Creates a Stripe charge request from payment information
     * 
     * @param payment The payment to be processed
     * @param paymentDetails Map containing Stripe-specific payment details
     * @return ChargeRequest object ready to be sent to Stripe API
     */
    public ChargeRequest createStripeChargeRequest(Payment payment, Map<String, String> paymentDetails) {
        logger.debug("Creating Stripe charge request for payment: {}", payment.getId());
        
        ChargeRequest request = new ChargeRequest();
        
        // Set payment amount and currency
        request.setAmount(payment.getAmount());
        request.setCurrency(payment.getCurrency());
        
        // Set description with order information
        request.setDescription("Payment for Order #" + payment.getOrderId());
        
        // Set customer reference if available
        if (payment.getCustomerReference() != null) {
            request.setCustomerId(payment.getCustomerReference());
        }
        
        // Set payment method details
        if (paymentDetails.containsKey("token")) {
            // If token is provided, use it (preferred approach for security)
            request.setToken(paymentDetails.get("token"));
        } else {
            // Otherwise, construct card details from parameters
            // NOTE: In production, you should avoid handling raw card details
            // FIXME: This should be removed and only token-based payments should be supported
            CardDetails cardDetails = new CardDetails();
            cardDetails.setNumber(paymentDetails.get("cardNumber"));
            cardDetails.setExpiryMonth(paymentDetails.get("expiryMonth"));
            cardDetails.setExpiryYear(paymentDetails.get("expiryYear"));
            cardDetails.setCvc(paymentDetails.get("cvc"));
            cardDetails.setName(paymentDetails.get("cardHolderName"));
            
            request.setCardDetails(cardDetails);
        }
        
        // Set metadata with additional information
        Map<String, String> metadata = new HashMap<>();
        metadata.put("orderId", payment.getOrderId().toString());
        metadata.put("paymentId", payment.getId().toString());
        request.setMetadata(metadata);
        
        // TODO: Add support for 3D Secure authentication for cards requiring it
        
        return request;
    }
    
    /**
     * Masks an API key to protect sensitive information in logs.
     * 
     * @param apiKey API key to mask
     * @return Masked API key that only shows the last 4 characters
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return "****" + apiKey.substring(apiKey.length() - 4);
    }
    
    /**
     * Determines transaction status based on response code from Stripe
     * 
     * @param responseCode Response code from Stripe API
     * @return Appropriate TransactionStatus based on response code
     */
    private TransactionStatus determineTransactionStatus(String responseCode) {
        if (responseCode == null) {
            return TransactionStatus.FAILED;
        }
        
        // Stripe success response codes typically indicate "succeeded" or "paid"
        if ("succeeded".equals(responseCode) || 
            "paid".equals(responseCode) || 
            "SUCCESS".equals(responseCode)) {
            return TransactionStatus.COMPLETED;
        }
        
        // Any other response code indicates a failed transaction
        return TransactionStatus.FAILED;
    }
    
    /**
     * Inner class that represents a Stripe charge request.
     * This encapsulates all parameters needed for Stripe payment API calls.
     */
    public static class ChargeRequest {
        private BigDecimal amount;
        private String currency;
        private String description;
        private String token;
        private CardDetails cardDetails;
        private String customerId;
        private Map<String, String> metadata;
        private boolean capture = true; // Whether to capture the charge immediately (vs. authorize only)
        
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
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getToken() {
            return token;
        }
        
        public void setToken(String token) {
            this.token = token;
        }
        
        public CardDetails getCardDetails() {
            return cardDetails;
        }
        
        public void setCardDetails(CardDetails cardDetails) {
            this.cardDetails = cardDetails;
        }
        
        public String getCustomerId() {
            return customerId;
        }
        
        public void setCustomerId(String customerId) {
            this.customerId = customerId;
        }
        
        public Map<String, String> getMetadata() {
            return metadata;
        }
        
        public void setMetadata(Map<String, String> metadata) {
            this.metadata = metadata;
        }
        
        public boolean isCapture() {
            return capture;
        }
        
        public void setCapture(boolean capture) {
            this.capture = capture;
        }
        
        /**
         * Validates the charge request to ensure it has all required fields.
         * 
         * @return true if the request is valid, false otherwise
         */
        public boolean isValid() {
            // Must have an amount and currency
            if (amount == null || currency == null || currency.isEmpty()) {
                return false;
            }
            
            // Must have either a token or card details
            if (token == null && cardDetails == null) {
                return false;
            }
            
            // If using card details, validate them
            if (cardDetails != null && !cardDetails.isValid()) {
                return false;
            }
            
            return true;
        }
    }
    
    /**
     * Inner class representing credit card details for Stripe API.
     * This should typically only be used for testing; in production,
     * token-based payments are strongly preferred for PCI compliance.
     */
    public static class CardDetails {
        private String number;
        private String expiryMonth;
        private String expiryYear;
        private String cvc;
        private String name;
        
        // Getters and setters
        
        public String getNumber() {
            return number;
        }
        
        public void setNumber(String number) {
            this.number = number;
        }
        
        public String getExpiryMonth() {
            return expiryMonth;
        }
        
        public void setExpiryMonth(String expiryMonth) {
            this.expiryMonth = expiryMonth;
        }
        
        public String getExpiryYear() {
            return expiryYear;
        }
        
        public void setExpiryYear(String expiryYear) {
            this.expiryYear = expiryYear;
        }
        
        public String getCvc() {
            return cvc;
        }
        
        public void setCvc(String cvc) {
            this.cvc = cvc;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        /**
         * Validates that all required card fields are present.
         * 
         * @return true if all required fields are present, false otherwise
         */
        public boolean isValid() {
            return number != null && !number.isEmpty() &&
                   expiryMonth != null && !expiryMonth.isEmpty() &&
                   expiryYear != null && !expiryYear.isEmpty() &&
                   cvc != null && !cvc.isEmpty();
            // Name is optional
        }
    }
    
    /**
     * Inner class that handles API communication with Stripe.
     * This is a simplified implementation that would need to be replaced
     * with actual Stripe SDK integration in a production environment.
     */
    private class StripeClient {
        private final StripeConfig config;
        
        public StripeClient(StripeConfig config) {
            this.config = config;
        }
        
        /**
         * Creates a charge through Stripe API
         * 
         * @param request Stripe charge request with payment details
         * @return API response with transaction details
         */
        public Map<String, String> createCharge(ChargeRequest request) {
            // This is a mock implementation
            // In a real application, this would use the Stripe SDK to call the API
            
            Map<String, String> response = new HashMap<>();
            
            try {
                // Simulate API call delay
                Thread.sleep(400);
                
                // Validate request
                if (!request.isValid()) {
                    response.put("responseCode", "invalid_request");
                    response.put("message", "Missing required payment details");
                    return response;
                }
                
                // Check amount is positive
                if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    response.put("responseCode", "invalid_amount");
                    response.put("message", "Payment amount must be greater than zero");
                    return response;
                }
                
                // Generate a mock Stripe charge ID
                String chargeId = "ch_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
                response.put("chargeId", chargeId);
                
                // Simulate success for most transactions
                response.put("responseCode", "succeeded");
                response.put("message", "Charge processed successfully");
                response.put("status", "succeeded");
                response.put("amount", request.getAmount().toString());
                response.put("currency", request.getCurrency());
                
                logger.debug("Stripe mock client created charge: {}", chargeId);
                
            } catch (Exception e) {
                logger.error("Error in mock Stripe client", e);
                response.put("responseCode", "processing_error");
                response.put("message", "System error: " + e.getMessage());
                response.put("status", "failed");
            }
            
            return response;
        }
        
        /**
         * Retrieves charge information from Stripe API
         * 
         * @param chargeId Stripe charge ID to retrieve
         * @return Charge information response
         */
        public Map<String, String> retrieveCharge(String chargeId) {
            // This is a mock implementation
            
            Map<String, String> response = new HashMap<>();
            
            try {
                // Simulate API call delay
                Thread.sleep(200);
                
                response.put("chargeId", chargeId);
                
                // Simple verification logic for mock
                if (chargeId != null && chargeId.startsWith("ch_")) {
                    response.put("status", "succeeded");
                    response.put("responseCode", "charge_found");
                    response.put("message", "Charge retrieved");
                    response.put("paid", "true");
                } else {
                    response.put("status", "failed");
                    response.put("responseCode", "invalid_charge_id");
                    response.put("message", "Charge could not be retrieved");
                    response.put("paid", "false");
                }
                
            } catch (Exception e) {
                logger.error("Error in mock Stripe verification", e);
                response.put("status", "error");
                response.put("responseCode", "system_error");
                response.put("message", "System error: " + e.getMessage());
                response.put("paid", "false");
            }
            
            return response;
        }
        
        /**
         * Creates a refund through Stripe API
         * 
         * @param refundRequest Map with refund details
         * @return Refund response
         */
        public Map<String, String> createRefund(Map<String, String> refundRequest) {
            // This is a mock implementation
            
            Map<String, String> response = new HashMap<>();
            
            try {
                // Simulate API call delay
                Thread.sleep(300);
                
                String chargeId = refundRequest.get("chargeId");
                
                if (chargeId == null || !chargeId.startsWith("ch_")) {
                    response.put("responseCode", "invalid_charge_id");
                    response.put("message", "Original charge ID is invalid");
                    return response;
                }
                
                // Generate a refund ID
                String refundId = "re_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
                response.put("refundId", refundId);
                response.put("chargeId", chargeId);
                
                // Simulate success for most refunds
                response.put("responseCode", "succeeded");
                response.put("message", "Refund processed successfully");
                response.put("status", "succeeded");
                
                logger.debug("Stripe mock client processed refund: {} for charge: {}", 
                            refundId, chargeId);
                
            } catch (Exception e) {
                logger.error("Error in mock Stripe refund processing", e);
                response.put("responseCode", "processing_error");
                response.put("message", "System error: " + e.getMessage());
                response.put("status", "failed");
            }
            
            return response;
        }
    }
}