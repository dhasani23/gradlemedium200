package com.gradlemedium200.core.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data transfer object for Payment entity.
 * This class represents payment information in the system.
 */
public class PaymentDTO {
    
    private Long id;
    private OrderDTO order;
    private LocalDateTime paymentDate;
    private BigDecimal amount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    
    /**
     * Default constructor
     */
    public PaymentDTO() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Constructs a new PaymentDTO with all required fields
     * 
     * @param id            Payment identifier
     * @param order         Order associated with the payment
     * @param paymentDate   Date when the payment was made
     * @param amount        Amount paid
     * @param paymentMethod Method used for payment
     * @param paymentStatus Status of the payment
     * @param transactionId Unique transaction ID
     */
    public PaymentDTO(Long id, OrderDTO order, LocalDateTime paymentDate, BigDecimal amount,
                    String paymentMethod, String paymentStatus, String transactionId) {
        this.id = id;
        this.order = order;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
    }
    
    /**
     * @return the payment ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * @param id the payment ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * @return the order associated with this payment
     */
    public OrderDTO getOrder() {
        return order;
    }
    
    /**
     * @param order the order to set
     */
    public void setOrder(OrderDTO order) {
        this.order = order;
    }
    
    /**
     * @return the payment date
     */
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    /**
     * @param paymentDate the payment date to set
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    /**
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * @return the payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * @return the payment status
     */
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    /**
     * @param paymentStatus the payment status to set
     */
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    /**
     * @return the transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }
    
    /**
     * @param transactionId the transaction ID to set
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    /**
     * Checks if the payment is complete
     * 
     * @return true if payment status indicates completion
     */
    public boolean isPaymentComplete() {
        // TODO: Implement proper status checking based on business rules
        return "COMPLETED".equals(paymentStatus) || "SETTLED".equals(paymentStatus);
    }
    
    /**
     * Validates if the payment information is valid
     * 
     * @return true if all required fields are present and valid
     */
    public boolean isValid() {
        // FIXME: Add more comprehensive validation logic
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 
            && paymentMethod != null && !paymentMethod.isEmpty()
            && transactionId != null && !transactionId.isEmpty();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentDTO that = (PaymentDTO) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(transactionId, that.transactionId) &&
               Objects.equals(paymentDate, that.paymentDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, transactionId, paymentDate);
    }
    
    @Override
    public String toString() {
        return "PaymentDTO{" +
               "id=" + id +
               ", orderId=" + (order != null ? order.getId() : null) +
               ", paymentDate=" + paymentDate +
               ", amount=" + amount +
               ", paymentMethod='" + paymentMethod + '\'' +
               ", paymentStatus='" + paymentStatus + '\'' +
               ", transactionId='" + transactionId + '\'' +
               '}';
    }
    
    /**
     * Builder for creating PaymentDTO instances
     */
    public static class Builder {
        private Long id;
        private OrderDTO order;
        private LocalDateTime paymentDate;
        private BigDecimal amount;
        private String paymentMethod;
        private String paymentStatus;
        private String transactionId;
        
        public Builder withId(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder withOrder(OrderDTO order) {
            this.order = order;
            return this;
        }
        
        public Builder withPaymentDate(LocalDateTime paymentDate) {
            this.paymentDate = paymentDate;
            return this;
        }
        
        public Builder withAmount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }
        
        public Builder withPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }
        
        public Builder withPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
            return this;
        }
        
        public Builder withTransactionId(String transactionId) {
            this.transactionId = transactionId;
            return this;
        }
        
        public PaymentDTO build() {
            return new PaymentDTO(id, order, paymentDate, amount, paymentMethod, paymentStatus, transactionId);
        }
    }
    
    /**
     * Creates a new builder instance
     * 
     * @return a new PaymentDTO builder
     */
    public static Builder builder() {
        return new Builder();
    }
}