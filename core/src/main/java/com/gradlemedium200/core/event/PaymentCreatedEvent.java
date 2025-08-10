package com.gradlemedium200.core.event;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

import com.gradlemedium200.core.model.Payment;

/**
 * Event fired when a payment is created in the system.
 * This event contains key information about the payment that was created
 * and can be used by other components to react to payment creation.
 */
public class PaymentCreatedEvent extends DomainEvent {
    
    /**
     * ID of the created payment
     */
    private final Long paymentId;
    
    /**
     * ID of the order associated with the payment
     */
    private final Long orderId;
    
    /**
     * Amount of the payment
     */
    private final BigDecimal amount;
    
    /**
     * Method used for the payment
     */
    private final String paymentMethod;
    
    /**
     * Unique transaction ID from the payment processor
     */
    private final String transactionId;

    /**
     * Creates a new PaymentCreatedEvent with the specified details.
     * 
     * @param paymentId      ID of the created payment
     * @param orderId        ID of the order associated with the payment
     * @param amount         Amount of the payment
     * @param paymentMethod  Method used for the payment
     * @param transactionId  Unique transaction ID from the payment processor
     */
    public PaymentCreatedEvent(Long paymentId, Long orderId, BigDecimal amount,
                              String paymentMethod, String transactionId) {
        super(UUID.randomUUID().toString(), System.currentTimeMillis(), "PAYMENT_SERVICE");
        
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
    }
    
    /**
     * Creates a new PaymentCreatedEvent from a Payment entity.
     * 
     * @param payment The payment entity from which to create the event
     * @return A new PaymentCreatedEvent instance
     * @throws IllegalArgumentException if payment is null
     */
    public static PaymentCreatedEvent fromPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        if (payment.getId() == null) {
            throw new IllegalArgumentException("Payment ID cannot be null");
        }
        
        if (payment.getOrder() == null || payment.getOrder().getId() == null) {
            throw new IllegalArgumentException("Order or Order ID cannot be null");
        }
        
        return new PaymentCreatedEvent(
            payment.getId(),
            payment.getOrder().getId(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getTransactionId()
        );
    }
    
    /**
     * Get the ID of the created payment
     * 
     * @return the payment ID
     */
    public Long getPaymentId() {
        return paymentId;
    }
    
    /**
     * Get the ID of the order associated with the payment
     * 
     * @return the order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Get the amount of the payment
     * 
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * Get the method used for the payment
     * 
     * @return the payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * Get the unique transaction ID from the payment processor
     * 
     * @return the transaction ID
     */
    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        PaymentCreatedEvent that = (PaymentCreatedEvent) o;
        
        return Objects.equals(paymentId, that.paymentId) &&
               Objects.equals(orderId, that.orderId) &&
               Objects.equals(amount, that.amount) &&
               Objects.equals(paymentMethod, that.paymentMethod) &&
               Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), paymentId, orderId, amount, paymentMethod, transactionId);
    }

    @Override
    public String toString() {
        return "PaymentCreatedEvent{" +
                "eventId='" + getEventId() + '\'' +
                ", timestamp=" + getTimestamp() +
                ", source='" + getSource() + '\'' +
                ", paymentId=" + paymentId +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", transactionId='" + transactionId + '\'' +
                '}';
    }
}