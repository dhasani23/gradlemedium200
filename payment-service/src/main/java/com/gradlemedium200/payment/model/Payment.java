package com.gradlemedium200.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core domain entity representing a payment in the system.
 * This class encapsulates all relevant information about payments processed
 * within the application.
 */
public class Payment {
    
    private Long id;
    private Long orderId;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String customerReference;
    
    /**
     * Default constructor
     */
    public Payment() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = PaymentStatus.PENDING;
    }
    
    /**
     * Constructs a new Payment with the essential fields
     * 
     * @param orderId Order identifier this payment is associated with
     * @param amount Payment amount
     * @param currency Payment currency code
     * @param paymentMethod Method used for this payment
     * @param customerReference Customer reference for the payment
     */
    public Payment(Long orderId, BigDecimal amount, String currency, 
                  PaymentMethod paymentMethod, String customerReference) {
        this();
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.customerReference = customerReference;
    }
    
    /**
     * Updates the payment status and the updatedAt timestamp
     * 
     * @param status New payment status
     */
    public void updateStatus(PaymentStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Checks if the payment has been completed successfully
     * 
     * @return true if payment status is COMPLETED, false otherwise
     */
    public boolean isCompleted() {
        return PaymentStatus.COMPLETED.equals(this.status);
    }
    
    /**
     * Checks if the payment has failed
     * 
     * @return true if payment status is FAILED, false otherwise
     */
    public boolean isFailed() {
        return PaymentStatus.FAILED.equals(this.status);
    }
    
    // Getters and Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public PaymentStatus getStatus() {
        return status;
    }
    
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getCustomerReference() {
        return customerReference;
    }
    
    public void setCustomerReference(String customerReference) {
        this.customerReference = customerReference;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(id, payment.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentMethod=" + paymentMethod +
                ", status=" + status +
                ", customerReference='" + customerReference + '\'' +
                '}';
    }

    // FIXME: Consider adding validation for amount to ensure it's positive
    
    // TODO: Implement payment validation logic
    // TODO: Add audit logging for payment status changes
}