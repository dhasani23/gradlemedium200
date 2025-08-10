package com.gradlemedium200.payment.dto;

import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Data Transfer Object for payment request information.
 * This class encapsulates all the necessary data required to process a payment request.
 */
public class PaymentRequest {
    
    private Long orderId;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private Map<String, String> paymentDetails;
    private String customerReference;
    
    /**
     * Default constructor
     */
    public PaymentRequest() {
        this.paymentDetails = new HashMap<>();
    }
    
    /**
     * Constructs a new PaymentRequest with all required fields
     * 
     * @param orderId ID of the order for which payment is being made
     * @param amount Payment amount
     * @param currency Payment currency code
     * @param paymentMethod Selected payment method
     * @param paymentDetails Payment method specific details
     * @param customerReference Customer reference for the payment
     */
    public PaymentRequest(Long orderId, BigDecimal amount, String currency, 
                         PaymentMethod paymentMethod, Map<String, String> paymentDetails,
                         String customerReference) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.paymentDetails = paymentDetails != null ? paymentDetails : new HashMap<>();
        this.customerReference = customerReference;
    }
    
    /**
     * Converts the request to a Payment entity
     * 
     * @return a new Payment entity based on the request data
     */
    public Payment toPayment() {
        Payment payment = new Payment();
        payment.setOrderId(this.orderId);
        payment.setAmount(this.amount);
        payment.setCurrency(this.currency);
        payment.setPaymentMethod(this.paymentMethod);
        payment.setCustomerReference(this.customerReference);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());
        
        return payment;
    }
    
    // Getters and Setters
    
    public Long getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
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
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public Map<String, String> getPaymentDetails() {
        return paymentDetails;
    }
    
    public void setPaymentDetails(Map<String, String> paymentDetails) {
        this.paymentDetails = paymentDetails != null ? paymentDetails : new HashMap<>();
    }
    
    public String getCustomerReference() {
        return customerReference;
    }
    
    public void setCustomerReference(String customerReference) {
        this.customerReference = customerReference;
    }
    
    /**
     * Add a specific payment detail entry
     * 
     * @param key The detail key
     * @param value The detail value
     * @return this PaymentRequest instance for method chaining
     */
    public PaymentRequest addPaymentDetail(String key, String value) {
        if (this.paymentDetails == null) {
            this.paymentDetails = new HashMap<>();
        }
        this.paymentDetails.put(key, value);
        return this;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentRequest that = (PaymentRequest) o;
        return Objects.equals(orderId, that.orderId) &&
               Objects.equals(customerReference, that.customerReference);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(orderId, customerReference);
    }
    
    @Override
    public String toString() {
        return "PaymentRequest{" +
                "orderId=" + orderId +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", customerReference='" + customerReference + '\'' +
                // Don't include payment details in toString for security reasons
                ", paymentDetails='" + (paymentDetails != null ? "present" : "absent") + '\'' +
                '}';
    }
    
    // TODO: Add validation for required fields (amount, orderId, paymentMethod)
    // TODO: Implement sanitization for input fields
    
    // FIXME: Secure sensitive payment details in memory
}