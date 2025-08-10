package com.gradlemedium200.payment.controller;

import com.gradlemedium200.payment.api.PaymentService;
import com.gradlemedium200.payment.dto.PaymentRequest;
import com.gradlemedium200.payment.dto.PaymentResponse;
import com.gradlemedium200.payment.model.Payment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

/**
 * REST controller that exposes payment processing endpoints.
 * Handles incoming payment requests, status checks, refunds,
 * and order-based payment retrieval.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger logger = Logger.getLogger(PaymentController.class.getName());

    /**
     * Service for payment operations
     */
    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Process a new payment
     *
     * @param request The payment request with payment details
     * @return ResponseEntity containing payment response with transaction details
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
        logger.info("Processing payment request: " + request);
        
        try {
            PaymentResponse response = paymentService.processPayment(request);
            logger.info("Payment processed successfully: " + response.getPaymentId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.severe("Error processing payment: " + e.getMessage());
            // FIXME: Implement proper error handling with specific error codes based on exception type
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieve the status of an existing payment
     *
     * @param paymentId The ID of the payment
     * @return ResponseEntity containing payment response with status details
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentStatus(@PathVariable Long paymentId) {
        logger.info("Getting status for payment: " + paymentId);
        
        try {
            PaymentResponse response = paymentService.getPaymentStatus(paymentId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.warning("Error retrieving payment status: " + e.getMessage());
            // TODO: Implement more specific error responses based on exception types
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Process a refund for an existing payment
     *
     * @param paymentId The ID of the payment to refund
     * @param amount The amount to refund
     * @return ResponseEntity containing payment response with refund details
     */
    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable Long paymentId,
            @RequestParam BigDecimal amount) {
        logger.info("Processing refund for payment: " + paymentId + " amount: " + amount);
        
        try {
            // Validate refund amount
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().build();
            }
            
            PaymentResponse response = paymentService.refundPayment(paymentId, amount);
            logger.info("Refund processed successfully for payment: " + paymentId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.severe("Error processing refund: " + e.getMessage());
            // FIXME: Add more granular error handling for different failure scenarios
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieve all payments associated with an order
     *
     * @param orderId The ID of the order
     * @return ResponseEntity containing list of payments
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getPaymentsByOrder(@PathVariable Long orderId) {
        logger.info("Retrieving payments for order: " + orderId);
        
        try {
            List<Payment> payments = paymentService.getPaymentsByOrderId(orderId);
            
            if (payments.isEmpty()) {
                logger.info("No payments found for order: " + orderId);
                // Return 204 No Content if no payments are found
                return ResponseEntity.noContent().build();
            }
            
            logger.info("Found " + payments.size() + " payments for order: " + orderId);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            logger.warning("Error retrieving payments for order: " + e.getMessage());
            // TODO: Implement more specific error handling based on exception types
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Health check endpoint for the payment service
     *
     * @return Simple OK response if the service is running
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        // TODO: Implement more comprehensive health checks including database connectivity
        return ResponseEntity.ok("Payment service is up and running");
    }
}