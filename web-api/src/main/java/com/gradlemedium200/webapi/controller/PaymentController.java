package com.gradlemedium200.webapi.controller;

import com.gradlemedium200.payment.api.PaymentService;
import com.gradlemedium200.webapi.model.ApiResponse;
import com.gradlemedium200.webapi.model.request.PaymentRequest;
import com.gradlemedium200.webapi.model.request.RefundRequest;
import com.gradlemedium200.webapi.model.request.PaymentVerificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for payment-related endpoints, handling payment processing,
 * verification, and refunds
 */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController implements ApiController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    private static final String API_VERSION = "v1";
    private static final String BASE_PATH = "/api/v1/payments";
    
    private final PaymentService paymentService;

    /**
     * Constructor with payment service
     * 
     * @param paymentService Service for payment operations
     */
    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Get the API version supported by this controller
     *
     * @return API version string
     */
    @Override
    public String getApiVersion() {
        return API_VERSION;
    }

    /**
     * Get the base request path for this controller
     *
     * @return Base path string
     */
    @Override
    public String getBasePath() {
        return BASE_PATH;
    }

    /**
     * Process a payment
     *
     * @param paymentRequest The payment request containing details
     * @return API response with payment result
     */
    @PostMapping
    public ResponseEntity<ApiResponse> processPayment(@Valid @RequestBody PaymentRequest paymentRequest) {
        logger.info("Processing payment for order ID: {}", paymentRequest.getOrderId());
        
        try {
            // Convert web API payment request to payment service DTO
            // FIXME: Implement proper DTO conversion instead of passing through
            Object paymentResponse = paymentService.processPayment(convertToServiceRequest(paymentRequest));
            
            return ResponseEntity.ok(new ApiResponse(
                    "success", 
                    "Payment processed successfully", 
                    paymentResponse, 
                    System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Payment processing failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(
                            "error",
                            "Payment processing failed: " + e.getMessage(),
                            null,
                            System.currentTimeMillis()));
        }
    }

    /**
     * Get payment details by ID
     *
     * @param paymentId ID of the payment to retrieve
     * @return API response with payment details
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse> getPaymentDetails(@PathVariable String paymentId) {
        logger.info("Getting payment details for payment ID: {}", paymentId);
        
        try {
            Object paymentDetails = paymentService.getPaymentStatus(paymentId);
            
            if (paymentDetails == null) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(new ApiResponse(
                    "success",
                    "Payment details retrieved",
                    paymentDetails,
                    System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to retrieve payment details", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(
                            "error",
                            "Failed to retrieve payment details: " + e.getMessage(),
                            null,
                            System.currentTimeMillis()));
        }
    }

    /**
     * Process a refund
     *
     * @param refundRequest The refund request containing details
     * @return API response with refund result
     */
    @PostMapping("/refunds")
    public ResponseEntity<ApiResponse> refundPayment(@Valid @RequestBody RefundRequest refundRequest) {
        logger.info("Processing refund for payment ID: {}", refundRequest.getPaymentId());
        
        try {
            // Convert web API refund request to payment service call
            Object refundResponse = paymentService.refundPayment(
                    refundRequest.getPaymentId(), 
                    refundRequest.getAmount());
            
            return ResponseEntity.ok(new ApiResponse(
                    "success",
                    "Refund processed successfully",
                    refundResponse,
                    System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Refund processing failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(
                            "error",
                            "Refund processing failed: " + e.getMessage(),
                            null,
                            System.currentTimeMillis()));
        }
    }

    /**
     * Verify payment status
     *
     * @param verificationRequest The verification request
     * @return API response with verification result
     */
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse> verifyPayment(@Valid @RequestBody PaymentVerificationRequest verificationRequest) {
        logger.info("Verifying payment status for payment ID: {}", verificationRequest.getPaymentId());
        
        try {
            // Implement payment verification logic
            // TODO: Add proper verification service call once implemented in the PaymentService
            boolean verified = paymentService.verifyPayment(verificationRequest.getPaymentId(), verificationRequest.getTransactionId());
            
            Map<String, Object> result = new HashMap<>();
            result.put("verified", verified);
            result.put("paymentId", verificationRequest.getPaymentId());
            result.put("transactionId", verificationRequest.getTransactionId());
            
            return ResponseEntity.ok(new ApiResponse(
                    "success",
                    verified ? "Payment verification successful" : "Payment verification failed",
                    result,
                    System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Payment verification failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(
                            "error",
                            "Payment verification failed: " + e.getMessage(),
                            null,
                            System.currentTimeMillis()));
        }
    }

    /**
     * Get available payment methods for user
     *
     * @param userId ID of the user
     * @return API response with available payment methods
     */
    @GetMapping("/methods/{userId}")
    public ResponseEntity<ApiResponse> getPaymentMethods(@PathVariable Long userId) {
        logger.info("Getting payment methods for user ID: {}", userId);
        
        try {
            // TODO: Implement real service call to get user payment methods when available
            List<Map<String, Object>> mockPaymentMethods = paymentService.getAvailablePaymentMethods(userId);
            
            return ResponseEntity.ok(new ApiResponse(
                    "success",
                    "Payment methods retrieved successfully",
                    mockPaymentMethods,
                    System.currentTimeMillis()));
        } catch (Exception e) {
            logger.error("Failed to retrieve payment methods", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(
                            "error",
                            "Failed to retrieve payment methods: " + e.getMessage(),
                            null,
                            System.currentTimeMillis()));
        }
    }
    
    /**
     * Converts web API payment request to service layer payment request
     * 
     * @param webRequest The web API payment request
     * @return Service layer payment request
     */
    private Object convertToServiceRequest(PaymentRequest webRequest) {
        // TODO: Implement proper DTO conversion when service layer DTOs are finalized
        // This is a placeholder implementation
        return webRequest;
    }
}