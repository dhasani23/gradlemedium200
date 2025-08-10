package com.gradlemedium200.core.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Core domain entity representing a payment in the system.
 * This class extends BaseEntity and contains all information related to
 * payments associated with orders.
 */
@Entity
@Table(name = "payments")
public class Payment extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;
    
    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @Column(name = "payment_method", length = 50, nullable = false)
    private String paymentMethod;
    
    @Column(name = "payment_status", length = 20, nullable = false)
    private String paymentStatus;
    
    @Column(name = "transaction_id", length = 100)
    private String transactionId;
    
    /**
     * Default constructor required by JPA
     */
    public Payment() {
        this.paymentDate = LocalDateTime.now();
        this.amount = BigDecimal.ZERO;
        this.paymentStatus = "PENDING";
    }
    
    /**
     * Constructor with essential payment information
     * 
     * @param order The order associated with this payment
     * @param amount The payment amount
     * @param paymentMethod The method used for payment
     */
    public Payment(Order order, BigDecimal amount, String paymentMethod) {
        this();
        this.order = order;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Full constructor with all payment details
     * 
     * @param order The order associated with this payment
     * @param paymentDate The date when the payment was made
     * @param amount The payment amount
     * @param paymentMethod The method used for payment
     * @param paymentStatus The status of the payment
     * @param transactionId The unique transaction ID from the payment processor
     */
    public Payment(Order order, LocalDateTime paymentDate, BigDecimal amount, 
                  String paymentMethod, String paymentStatus, String transactionId) {
        this.order = order;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
    }
    
    /**
     * Updates the status of the payment.
     * 
     * @param newStatus The new status for the payment
     */
    public void updateStatus(String newStatus) {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment status cannot be null or empty");
        }
        
        // Save previous status for potential event publishing or logging
        String previousStatus = this.paymentStatus;
        this.paymentStatus = newStatus;
        
        // Update payment date if transitioning to COMPLETED status for the first time
        if ("COMPLETED".equals(newStatus) && !"COMPLETED".equals(previousStatus)) {
            this.paymentDate = LocalDateTime.now();
        }
        
        // TODO: Implement status transition validation logic
        // FIXME: Add notification or event publishing for status changes
    }
    
    /**
     * Checks if the payment is completed.
     * 
     * @return true if the payment status is "COMPLETED", false otherwise
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(this.paymentStatus);
    }
    
    /**
     * Checks if the payment has failed.
     * 
     * @return true if the payment status is "FAILED", false otherwise
     */
    public boolean isFailed() {
        return "FAILED".equals(this.paymentStatus);
    }
    
    /**
     * Checks if the payment is pending.
     * 
     * @return true if the payment status is "PENDING", false otherwise
     */
    public boolean isPending() {
        return "PENDING".equals(this.paymentStatus);
    }
    
    /**
     * Validates if the payment amount matches the order total.
     * 
     * @return true if the payment amount matches the order total, false otherwise
     */
    public boolean validatePaymentAmount() {
        if (order == null) {
            return false;
        }
        
        return amount.compareTo(order.getTotalAmount()) == 0;
    }
    
    /**
     * Validates the payment transaction based on payment status and amount.
     * 
     * @return true if the payment is valid, false otherwise
     */
    public boolean isValid() {
        // Payment must have an order
        if (order == null) {
            return false;
        }
        
        // Amount must be positive
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // Method and status should not be null
        if (paymentMethod == null || paymentStatus == null) {
            return false;
        }
        
        // Completed payments must have a transaction ID
        if (isCompleted() && (transactionId == null || transactionId.trim().isEmpty())) {
            return false;
        }
        
        return true;
    }
    
    // Getters and Setters
    
    public Order getOrder() {
        return order;
    }
    
    public void setOrder(Order order) {
        this.order = order;
    }
    
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Payment amount cannot be null or negative");
        }
        this.amount = amount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        Payment payment = (Payment) o;
        
        return Objects.equals(order, payment.order) &&
               Objects.equals(paymentDate, payment.paymentDate) &&
               Objects.equals(transactionId, payment.transactionId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), order, paymentDate, transactionId);
    }
    
    @Override
    public String toString() {
        return "Payment{" +
                "id=" + getId() +
                ", order=" + (order != null ? order.getOrderNumber() : "null") +
                ", paymentDate=" + paymentDate +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", transactionId='" + transactionId + '\'' +
                '}';
    }
}