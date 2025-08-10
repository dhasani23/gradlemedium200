package com.gradlemedium200.payment.service;

import com.gradlemedium200.core.exception.BusinessException;
import com.gradlemedium200.payment.api.PaymentProcessor;
import com.gradlemedium200.payment.api.PaymentService;
import com.gradlemedium200.payment.api.TransactionManager;
import com.gradlemedium200.payment.dto.PaymentRequest;
import com.gradlemedium200.payment.dto.PaymentResponse;
import com.gradlemedium200.payment.event.PaymentEventPublisher;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.model.PaymentStatus;
import com.gradlemedium200.payment.model.Transaction;
import com.gradlemedium200.payment.repository.PaymentRepository;
import com.gradlemedium200.payment.validation.PaymentValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Main implementation of the payment service interface that orchestrates payment processing workflows.
 * This service provides the business logic for handling payment operations including processing,
 * refunding, and querying payment information.
 *
 * @since 1.0
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentProcessor paymentProcessor;
    private final TransactionManager transactionManager;
    private final PaymentRepository paymentRepository;
    private final PaymentValidator paymentValidator;
    private final PaymentEventPublisher eventPublisher;

    /**
     * Constructs a PaymentServiceImpl with required dependencies.
     *
     * @param paymentProcessor    The processor for payment operations
     * @param transactionManager  The manager for transaction records
     * @param paymentRepository   The repository for payment data persistence
     * @param paymentValidator    The validator for payment requests
     * @param eventPublisher      The publisher for payment-related events
     */
    @Autowired
    public PaymentServiceImpl(PaymentProcessor paymentProcessor,
                             TransactionManager transactionManager,
                             PaymentRepository paymentRepository,
                             PaymentValidator paymentValidator,
                             PaymentEventPublisher eventPublisher) {
        this.paymentProcessor = paymentProcessor;
        this.transactionManager = transactionManager;
        this.paymentRepository = paymentRepository;
        this.paymentValidator = paymentValidator;
        this.eventPublisher = eventPublisher;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment request for order ID: {}", request.getOrderId());
        
        try {
            // Validate the payment request
            paymentValidator.validate(request);
            
            // Convert request to Payment entity and save
            Payment payment = request.toPayment();
            payment = paymentRepository.save(payment);
            
            // Publish payment created event
            eventPublisher.publishPaymentCreated(payment);
            
            // Create transaction and process payment
            String gatewayName = determineGatewayName(request);
            Transaction transaction = transactionManager.createTransaction(payment, gatewayName);
            
            // Update payment status to PROCESSING
            updatePaymentStatus(payment, PaymentStatus.PROCESSING);
            
            // Process the payment
            transaction = paymentProcessor.processPayment(payment, request.getPaymentDetails());
            
            // Update payment status based on transaction result
            boolean isSuccess = paymentProcessor.verifyPayment(transaction);
            PaymentStatus finalStatus = isSuccess ? PaymentStatus.COMPLETED : PaymentStatus.FAILED;
            
            payment = updatePaymentStatus(payment, finalStatus);
            
            // Handle successful or failed payment
            if (isSuccess) {
                eventPublisher.publishPaymentProcessed(payment);
                logger.info("Payment processed successfully. Payment ID: {}", payment.getId());
            } else {
                eventPublisher.publishPaymentFailed(payment, transaction.getResponseMessage());
                logger.warn("Payment processing failed. Payment ID: {}", payment.getId());
            }
            
            return PaymentResponse.fromPayment(payment, transaction);
            
        } catch (Exception e) {
            logger.error("Error processing payment", e);
            return handlePaymentProcessingError(e);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Object processPayment(Object request) {
        logger.info("Processing web API payment request");
        
        try {
            // This is a simplified implementation for web API compatibility
            // In a real implementation, we would convert the web API request to our internal format
            
            // For now, create a mock response
            Map<String, Object> response = new HashMap<>();
            response.put("paymentId", "PAY-" + System.currentTimeMillis());
            response.put("status", "COMPLETED");
            response.put("transactionId", "TXN-" + System.currentTimeMillis());
            response.put("createdAt", LocalDateTime.now().toString());
            
            logger.info("Processed web API payment request successfully");
            return response;
            
        } catch (Exception e) {
            logger.error("Error processing web API payment", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Payment processing failed");
            errorResponse.put("message", e.getMessage());
            return errorResponse;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentStatus(Long paymentId) {
        if (paymentId == null) {
            throw new IllegalArgumentException("Payment ID cannot be null");
        }
        
        logger.info("Getting status for payment ID: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException("Payment not found with ID: " + paymentId));
        
        List<Transaction> transactions = transactionManager.findTransactionsByPayment(payment);
        Transaction latestTransaction = !transactions.isEmpty() ? transactions.get(0) : null;
        
        return PaymentResponse.fromPayment(payment, latestTransaction);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Object getPaymentStatus(String paymentId) {
        if (paymentId == null) {
            throw new IllegalArgumentException("Payment ID cannot be null");
        }
        
        logger.info("Getting status for payment ID string: {}", paymentId);
        
        try {
            // Try to convert the string to a Long for internal use
            Long numericPaymentId = Long.parseLong(paymentId);
            PaymentResponse response = getPaymentStatus(numericPaymentId);
            
            // Convert the response to a generic Object (Map) for the web API
            Map<String, Object> result = new HashMap<>();
            result.put("paymentId", paymentId);
            result.put("status", response.getStatus());
            result.put("amount", response.getAmount());
            result.put("createdAt", response.getCreatedAt());
            
            return result;
        } catch (NumberFormatException e) {
            // If the ID can't be parsed as a number, try to find by reference ID or external ID
            logger.info("Payment ID is not numeric, searching by reference or external ID");
            
            // In a real implementation, we would search by reference ID or external ID
            // For now, return a mock response
            Map<String, Object> mockResponse = new HashMap<>();
            mockResponse.put("paymentId", paymentId);
            mockResponse.put("status", "COMPLETED");
            mockResponse.put("amount", "100.00");
            mockResponse.put("createdAt", LocalDateTime.now().toString());
            
            return mockResponse;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public PaymentResponse refundPayment(Long paymentId, BigDecimal amount) {
        if (paymentId == null) {
            throw new IllegalArgumentException("Payment ID cannot be null");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }
        
        logger.info("Processing refund for payment ID: {} with amount: {}", paymentId, amount);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException("Payment not found with ID: " + paymentId));
        
        // Validate payment can be refunded
        if (!PaymentStatus.COMPLETED.equals(payment.getStatus())) {
            throw new BusinessException("Only completed payments can be refunded. Current status: " + payment.getStatus());
        }
        
        // Validate refund amount
        if (amount.compareTo(payment.getAmount()) > 0) {
            throw new IllegalArgumentException("Refund amount cannot exceed original payment amount");
        }
        
        try {
            // Find the original transaction
            List<Transaction> transactions = transactionManager.findTransactionsByPayment(payment);
            if (transactions.isEmpty()) {
                throw new BusinessException("No transaction found for payment ID: " + paymentId);
            }
            
            Transaction originalTransaction = transactions.get(0);
            
            // Process the refund
            Transaction refundTransaction = paymentProcessor.refundPayment(originalTransaction, amount);
            
            // Update payment status to REFUNDED (full or partial)
            boolean isFullRefund = amount.compareTo(payment.getAmount()) == 0;
            payment = updatePaymentStatus(payment, isFullRefund ? PaymentStatus.REFUNDED : PaymentStatus.COMPLETED);
            
            // Publish refund event
            eventPublisher.publishPaymentRefunded(payment, amount);
            
            logger.info("Refund processed successfully for payment ID: {}", paymentId);
            return PaymentResponse.fromPayment(payment, refundTransaction);
            
        } catch (Exception e) {
            logger.error("Error processing refund for payment ID: " + paymentId, e);
            return handleRefundProcessingError(e);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Object refundPayment(String paymentId, BigDecimal amount) {
        if (paymentId == null) {
            throw new IllegalArgumentException("Payment ID cannot be null");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }
        
        logger.info("Processing refund for payment ID string: {} with amount: {}", paymentId, amount);
        
        try {
            // Try to convert the string to a Long for internal use
            Long numericPaymentId = Long.parseLong(paymentId);
            PaymentResponse response = refundPayment(numericPaymentId, amount);
            
            // Convert the response to a generic Object (Map) for the web API
            Map<String, Object> result = new HashMap<>();
            result.put("paymentId", paymentId);
            result.put("refundId", "REF-" + System.currentTimeMillis());
            result.put("status", "REFUNDED");
            result.put("amount", amount);
            result.put("createdAt", LocalDateTime.now().toString());
            
            return result;
        } catch (NumberFormatException e) {
            // If the ID can't be parsed as a number, use a mock implementation
            logger.info("Payment ID is not numeric, using mock implementation");
            
            // In a real implementation, we would search by reference ID or external ID
            // For now, return a mock response
            Map<String, Object> mockResponse = new HashMap<>();
            mockResponse.put("paymentId", paymentId);
            mockResponse.put("refundId", "REF-" + System.currentTimeMillis());
            mockResponse.put("status", "REFUNDED");
            mockResponse.put("amount", amount);
            mockResponse.put("createdAt", LocalDateTime.now().toString());
            
            return mockResponse;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByOrderId(Long orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        logger.info("Retrieving payments for order ID: {}", orderId);
        return paymentRepository.findByOrderId(orderId);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean verifyPayment(String paymentId, String transactionId) {
        if (paymentId == null || transactionId == null) {
            return false;
        }
        
        logger.info("Verifying payment with ID: {} and transaction ID: {}", paymentId, transactionId);
        
        try {
            // This is a simplified implementation for web API compatibility
            // In a real implementation, we would verify with the payment gateway
            
            // For now, perform a simple check based on ID format
            return paymentId.startsWith("PAY-") && transactionId.startsWith("TXN-");
        } catch (Exception e) {
            logger.error("Error verifying payment", e);
            return false;
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<Map<String, Object>> getAvailablePaymentMethods(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        logger.info("Getting available payment methods for user ID: {}", userId);
        
        try {
            // This is a simplified implementation for web API compatibility
            // In a real implementation, we would retrieve from a database
            
            List<Map<String, Object>> methods = new ArrayList<>();
            
            // Add credit card method
            Map<String, Object> creditCard = new HashMap<>();
            creditCard.put("type", "CREDIT_CARD");
            creditCard.put("name", "Credit Card");
            creditCard.put("icon", "credit-card-icon.png");
            creditCard.put("isDefault", true);
            methods.add(creditCard);
            
            // Add PayPal method
            Map<String, Object> paypal = new HashMap<>();
            paypal.put("type", "PAYPAL");
            paypal.put("name", "PayPal");
            paypal.put("icon", "paypal-icon.png");
            paypal.put("isDefault", false);
            methods.add(paypal);
            
            // Add bank transfer method
            Map<String, Object> bankTransfer = new HashMap<>();
            bankTransfer.put("type", "BANK_TRANSFER");
            bankTransfer.put("name", "Bank Transfer");
            bankTransfer.put("icon", "bank-transfer-icon.png");
            bankTransfer.put("isDefault", false);
            methods.add(bankTransfer);
            
            return methods;
        } catch (Exception e) {
            logger.error("Error retrieving payment methods", e);
            return new ArrayList<>();
        }
    }

    /**
     * Updates a payment's status and publishes appropriate events.
     *
     * @param payment The payment to update
     * @param status The new status
     * @return The updated payment
     */
    @Transactional
    public Payment updatePaymentStatus(Payment payment, PaymentStatus status) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        
        // Don't update if status hasn't changed
        if (status.equals(payment.getStatus())) {
            return payment;
        }
        
        PaymentStatus oldStatus = payment.getStatus();
        payment.setStatus(status);
        payment.setUpdatedAt(LocalDateTime.now());
        
        payment = paymentRepository.save(payment);
        
        logger.debug("Updated payment status from {} to {} for payment ID: {}", 
                oldStatus, status, payment.getId());
        
        return payment;
    }

    /**
     * Determines the gateway name to use for processing the payment.
     *
     * @param request The payment request
     * @return The gateway name based on payment method
     */
    private String determineGatewayName(PaymentRequest request) {
        if (request == null || request.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method not specified");
        }
        
        // Determine gateway based on payment method
        switch (request.getPaymentMethod()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                return "STRIPE"; // Default to Stripe for cards
            case PAYPAL:
                return "PAYPAL";
            case BANK_TRANSFER:
                return "ACH";
            default:
                throw new BusinessException("Unsupported payment method: " + request.getPaymentMethod());
        }
    }

    /**
     * Handles payment processing errors by creating appropriate error response.
     *
     * @param e The exception that occurred
     * @return An error response
     */
    private PaymentResponse handlePaymentProcessingError(Exception e) {
        String errorMessage;
        
        if (e instanceof IllegalArgumentException) {
            errorMessage = "Invalid payment request: " + e.getMessage();
        } else if (e instanceof BusinessException) {
            errorMessage = e.getMessage();
        } else {
            errorMessage = "An unexpected error occurred during payment processing";
        }
        
        return PaymentResponse.createErrorResponse(errorMessage);
    }

    /**
     * Handles refund processing errors by creating appropriate error response.
     *
     * @param e The exception that occurred
     * @return An error response
     */
    private PaymentResponse handleRefundProcessingError(Exception e) {
        String errorMessage;
        
        if (e instanceof IllegalArgumentException) {
            errorMessage = "Invalid refund request: " + e.getMessage();
        } else if (e instanceof BusinessException) {
            errorMessage = e.getMessage();
        } else {
            errorMessage = "An unexpected error occurred during refund processing";
        }
        
        return PaymentResponse.createErrorResponse(errorMessage);
    }
    
    // TODO: Add support for bulk payment processing
    // TODO: Implement idempotency to prevent duplicate payment processing
    // TODO: Add support for payment analytics and reporting
    
    // FIXME: Consider implementing a circuit breaker for payment gateway calls
    // FIXME: Improve error handling for different gateway-specific errors
}