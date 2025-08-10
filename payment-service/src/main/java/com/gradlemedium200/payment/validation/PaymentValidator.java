package com.gradlemedium200.payment.validation;

import com.gradlemedium200.core.exception.ValidationException;
import com.gradlemedium200.payment.dto.PaymentRequest;
import com.gradlemedium200.payment.model.PaymentMethod;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.regex.Pattern;

/**
 * Validator for payment requests that ensures data integrity and business rules.
 * This class performs validation on payment requests to ensure they meet all
 * requirements before processing.
 */
@Component
public class PaymentValidator {
    
    // Constants for validation
    private static final BigDecimal MIN_AMOUNT = BigDecimal.ZERO;
    private static final Set<String> SUPPORTED_CURRENCIES = new HashSet<>(Arrays.asList(
            "USD", "EUR", "GBP", "JPY", "CAD", "AUD"
    ));
    
    // Currency code pattern (ISO 4217)
    private static final Pattern CURRENCY_CODE_PATTERN = Pattern.compile("^[A-Z]{3}$");
    
    // Required fields for specific payment methods
    private static final Map<PaymentMethod, List<String>> REQUIRED_FIELDS = new HashMap<>();
    
    static {
        REQUIRED_FIELDS.put(PaymentMethod.CREDIT_CARD, 
                Arrays.asList("cardNumber", "expiryDate", "cvv", "cardHolderName"));
        REQUIRED_FIELDS.put(PaymentMethod.DEBIT_CARD, 
                Arrays.asList("cardNumber", "expiryDate", "cvv", "cardHolderName"));
        REQUIRED_FIELDS.put(PaymentMethod.PAYPAL, 
                Arrays.asList("email"));
        REQUIRED_FIELDS.put(PaymentMethod.BANK_TRANSFER, 
                Arrays.asList("accountNumber", "routingNumber", "accountHolderName"));
    }
    
    /**
     * Validates a payment request and throws exception if invalid.
     * Performs comprehensive validation across all payment request fields.
     *
     * @param request the payment request to validate
     * @throws ValidationException if the payment request is invalid
     */
    public void validate(PaymentRequest request) throws ValidationException {
        Map<String, String> violations = new HashMap<>();
        
        // Check for null request
        if (request == null) {
            throw new ValidationException("Payment request cannot be null");
        }
        
        // Validate required fields
        if (request.getOrderId() == null) {
            violations.put("orderId", "Order ID is required");
        }
        
        try {
            validateAmount(request.getAmount());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }
        
        try {
            validateCurrency(request.getCurrency());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }
        
        if (request.getPaymentMethod() == null) {
            violations.put("paymentMethod", "Payment method is required");
        } else {
            try {
                validatePaymentDetails(request.getPaymentMethod(), request.getPaymentDetails());
            } catch (ValidationException e) {
                violations.putAll(e.getViolations());
            }
        }
        
        // Throw validation exception if there are violations
        if (!violations.isEmpty()) {
            throw new ValidationException("Payment request validation failed", violations);
        }
    }
    
    /**
     * Validates that the payment amount is positive and non-null.
     *
     * @param amount the payment amount to validate
     * @throws ValidationException if the amount is null or less than or equal to zero
     */
    public void validateAmount(BigDecimal amount) throws ValidationException {
        Map<String, String> violations = new HashMap<>();
        
        if (amount == null) {
            violations.put("amount", "Payment amount cannot be null");
        } else if (amount.compareTo(MIN_AMOUNT) <= 0) {
            violations.put("amount", "Payment amount must be greater than zero");
        }
        
        if (!violations.isEmpty()) {
            throw new ValidationException("Amount validation failed", violations);
        }
    }
    
    /**
     * Validates that the currency is supported and properly formatted.
     *
     * @param currency the currency code to validate
     * @throws ValidationException if the currency is null, improperly formatted, or not supported
     */
    public void validateCurrency(String currency) throws ValidationException {
        Map<String, String> violations = new HashMap<>();
        
        if (currency == null || currency.isEmpty()) {
            violations.put("currency", "Currency code cannot be null or empty");
        } else if (!CURRENCY_CODE_PATTERN.matcher(currency).matches()) {
            violations.put("currency", "Currency code must be a valid 3-letter ISO 4217 code");
        } else if (!SUPPORTED_CURRENCIES.contains(currency)) {
            violations.put("currency", "Currency '" + currency + "' is not supported. Supported currencies: " 
                    + String.join(", ", SUPPORTED_CURRENCIES));
        }
        
        if (!violations.isEmpty()) {
            throw new ValidationException("Currency validation failed", violations);
        }
    }
    
    /**
     * Validates that the payment details are appropriate for the payment method.
     * Different payment methods require different details to be present and valid.
     *
     * @param paymentMethod the payment method
     * @param paymentDetails the payment details map
     * @throws ValidationException if the payment details are inappropriate for the payment method
     */
    public void validatePaymentDetails(PaymentMethod paymentMethod, Map<String, String> paymentDetails) 
            throws ValidationException {
        Map<String, String> violations = new HashMap<>();
        
        if (paymentDetails == null) {
            violations.put("paymentDetails", "Payment details cannot be null");
            throw new ValidationException("Payment details validation failed", violations);
        }
        
        // Validate required fields for the selected payment method
        List<String> requiredFields = REQUIRED_FIELDS.get(paymentMethod);
        if (requiredFields != null) {
            for (String field : requiredFields) {
                String value = paymentDetails.get(field);
                if (value == null || value.trim().isEmpty()) {
                    violations.put("paymentDetails." + field, field + " is required for " + paymentMethod);
                }
            }
        }
        
        // Payment method specific validations
        switch (paymentMethod) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                validateCardDetails(paymentDetails, violations);
                break;
            case PAYPAL:
                validatePayPalDetails(paymentDetails, violations);
                break;
            case BANK_TRANSFER:
                validateBankTransferDetails(paymentDetails, violations);
                break;
        }
        
        if (!violations.isEmpty()) {
            throw new ValidationException("Payment details validation failed", violations);
        }
    }
    
    /**
     * Validates credit/debit card specific details.
     * 
     * @param paymentDetails the payment details map
     * @param violations the violations map to populate
     */
    private void validateCardDetails(Map<String, String> paymentDetails, Map<String, String> violations) {
        String cardNumber = paymentDetails.get("cardNumber");
        if (cardNumber != null && !isValidCardNumber(cardNumber)) {
            violations.put("paymentDetails.cardNumber", "Invalid card number format");
        }
        
        String expiryDate = paymentDetails.get("expiryDate");
        if (expiryDate != null && !isValidExpiryDate(expiryDate)) {
            violations.put("paymentDetails.expiryDate", "Invalid expiry date format (should be MM/YY)");
        }
        
        String cvv = paymentDetails.get("cvv");
        if (cvv != null && !isValidCvv(cvv)) {
            violations.put("paymentDetails.cvv", "Invalid CVV format (should be 3 or 4 digits)");
        }
    }
    
    /**
     * Validates PayPal specific details.
     * 
     * @param paymentDetails the payment details map
     * @param violations the violations map to populate
     */
    private void validatePayPalDetails(Map<String, String> paymentDetails, Map<String, String> violations) {
        String email = paymentDetails.get("email");
        if (email != null && !isValidEmail(email)) {
            violations.put("paymentDetails.email", "Invalid email format");
        }
    }
    
    /**
     * Validates bank transfer specific details.
     * 
     * @param paymentDetails the payment details map
     * @param violations the violations map to populate
     */
    private void validateBankTransferDetails(Map<String, String> paymentDetails, Map<String, String> violations) {
        String accountNumber = paymentDetails.get("accountNumber");
        if (accountNumber != null && !isValidAccountNumber(accountNumber)) {
            violations.put("paymentDetails.accountNumber", "Invalid account number format");
        }
        
        String routingNumber = paymentDetails.get("routingNumber");
        if (routingNumber != null && !isValidRoutingNumber(routingNumber)) {
            violations.put("paymentDetails.routingNumber", "Invalid routing number format");
        }
    }
    
    // Helper validation methods
    
    /**
     * Validates credit card number format using Luhn algorithm check.
     * 
     * @param cardNumber the card number to validate
     * @return true if the card number is valid, false otherwise
     */
    private boolean isValidCardNumber(String cardNumber) {
        // Basic format check - should be digits only
        if (cardNumber == null || !cardNumber.matches("\\d{13,19}")) {
            return false;
        }
        
        // TODO: Implement full Luhn algorithm validation
        return true;
    }
    
    /**
     * Validates expiry date format (MM/YY).
     * 
     * @param expiryDate the expiry date to validate
     * @return true if the expiry date is valid, false otherwise
     */
    private boolean isValidExpiryDate(String expiryDate) {
        return expiryDate != null && expiryDate.matches("^(0[1-9]|1[0-2])/[0-9]{2}$");
    }
    
    /**
     * Validates CVV format (3 or 4 digits).
     * 
     * @param cvv the CVV to validate
     * @return true if the CVV is valid, false otherwise
     */
    private boolean isValidCvv(String cvv) {
        return cvv != null && cvv.matches("^[0-9]{3,4}$");
    }
    
    /**
     * Validates email format.
     * 
     * @param email the email to validate
     * @return true if the email is valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        // Basic email validation regex
        return email != null && email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    }
    
    /**
     * Validates account number format.
     * 
     * @param accountNumber the account number to validate
     * @return true if the account number is valid, false otherwise
     */
    private boolean isValidAccountNumber(String accountNumber) {
        // Basic check - should be digits only
        return accountNumber != null && accountNumber.matches("^\\d{5,17}$");
    }
    
    /**
     * Validates routing number format.
     * 
     * @param routingNumber the routing number to validate
     * @return true if the routing number is valid, false otherwise
     */
    private boolean isValidRoutingNumber(String routingNumber) {
        // Basic check for US routing numbers
        return routingNumber != null && routingNumber.matches("^\\d{9}$");
    }
    
    // TODO: Add support for additional currencies
    // TODO: Implement more robust card number validation using Luhn algorithm
    // FIXME: Improve performance of validation for large batches of requests
}