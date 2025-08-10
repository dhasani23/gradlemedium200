package com.gradlemedium200.core.validation;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.gradlemedium200.core.exception.ValidationException;
import com.gradlemedium200.core.model.Payment;

/**
 * Validator implementation for payment validation.
 * This class provides validation for Payment entities and related payment data.
 */
public class PaymentValidator implements Validator {

    /**
     * Set of valid payment methods accepted by the system.
     */
    private static final Set<String> VALID_PAYMENT_METHODS = new HashSet<>(
            Arrays.asList("CREDIT_CARD", "DEBIT_CARD", "PAYPAL", "BANK_TRANSFER", "CRYPTO"));

    /**
     * Minimum payment amount allowed.
     */
    private static final BigDecimal MIN_AMOUNT = BigDecimal.ZERO;

    /**
     * Maximum payment amount allowed.
     * FIXME: This limit should be configurable or obtained from a configuration service
     */
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");

    /**
     * Validates a payment object.
     * 
     * @param object The payment object to validate
     * @throws ValidationException If the payment fails validation
     * @throws ClassCastException If the provided object is not a Payment
     */
    @Override
    public void validate(Object object) throws ValidationException {
        if (object == null) {
            throw new ValidationException("Payment cannot be null");
        }
        
        if (!(object instanceof Payment)) {
            throw new ValidationException("Object is not a valid Payment");
        }
        
        Payment payment = (Payment) object;
        
        // Create a map to collect all validation violations
        java.util.Map<String, String> violations = new java.util.HashMap<>();
        
        // Validate required fields
        if (payment.getOrder() == null) {
            violations.put("order", "Order is required");
        }
        
        // Validate amount
        try {
            validateAmount(payment.getAmount());
        } catch (ValidationException e) {
            violations.put("amount", e.getMessage());
        }
        
        // Validate payment method
        try {
            validatePaymentMethod(payment.getPaymentMethod());
        } catch (ValidationException e) {
            violations.put("paymentMethod", e.getMessage());
        }
        
        // Check transaction ID for completed payments
        if ("COMPLETED".equals(payment.getPaymentStatus()) && 
                (payment.getTransactionId() == null || payment.getTransactionId().trim().isEmpty())) {
            violations.put("transactionId", "Transaction ID is required for completed payments");
        }
        
        // Check payment date
        if (payment.getPaymentDate() == null) {
            violations.put("paymentDate", "Payment date is required");
        }
        
        // If there are any violations, throw an exception with all collected errors
        if (!violations.isEmpty()) {
            throw new ValidationException("Payment validation failed", violations);
        }
    }

    /**
     * Checks if a payment is valid without throwing an exception.
     * 
     * @param object The payment object to validate
     * @return true if the payment is valid, false otherwise
     */
    @Override
    public boolean isValid(Object object) {
        try {
            validate(object);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }

    /**
     * Validates a payment amount.
     * 
     * @param amount The amount to validate
     * @throws ValidationException If the amount is invalid
     */
    public void validateAmount(BigDecimal amount) throws ValidationException {
        if (amount == null) {
            throw new ValidationException("Payment amount cannot be null");
        }
        
        if (amount.compareTo(MIN_AMOUNT) <= 0) {
            throw new ValidationException("Payment amount must be greater than zero");
        }
        
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ValidationException("Payment amount exceeds maximum allowed value");
        }
        
        // TODO: Implement currency-specific validation rules
        // TODO: Add validation for decimal places based on currency
    }

    /**
     * Validates a payment method.
     * 
     * @param paymentMethod The payment method to validate
     * @throws ValidationException If the payment method is invalid
     */
    public void validatePaymentMethod(String paymentMethod) throws ValidationException {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new ValidationException("Payment method cannot be empty");
        }
        
        if (!VALID_PAYMENT_METHODS.contains(paymentMethod)) {
            throw new ValidationException("Invalid payment method: " + paymentMethod + 
                                         ". Valid methods are: " + VALID_PAYMENT_METHODS);
        }
        
        // TODO: Add additional validation for specific payment methods
        // For example, if payment method is CREDIT_CARD, validate card details
    }
}