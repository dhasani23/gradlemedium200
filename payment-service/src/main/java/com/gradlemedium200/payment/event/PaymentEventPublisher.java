package com.gradlemedium200.payment.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.gradlemedium200.payment.model.Payment;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publisher for payment-related events that other services can subscribe to.
 * 
 * This class encapsulates the event publishing logic for payment events, providing
 * a clean API for publishing various payment-related events that can be consumed 
 * by other components in the application.
 */
@Component
public class PaymentEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    /**
     * Constructs a new PaymentEventPublisher with the given Spring ApplicationEventPublisher.
     *
     * @param eventPublisher Spring's event publisher used to publish events
     */
    public PaymentEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publishes a payment created event.
     * This event should be published when a new payment is created in the system.
     *
     * @param payment the payment that was created
     */
    public void publishPaymentCreated(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when publishing creation event");
        }
        
        PaymentEvent event = new PaymentEvent(this, payment, PaymentEventType.CREATED);
        eventPublisher.publishEvent(event);
    }

    /**
     * Publishes a payment processed event.
     * This event should be published when a payment has been successfully processed.
     *
     * @param payment the payment that was processed
     */
    public void publishPaymentProcessed(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when publishing processed event");
        }
        
        // For processed payments, we should ensure the payment status is appropriate
        if (!payment.isCompleted()) {
            // FIXME: This might be too restrictive. Consider if we should publish anyway
            // with a warning log instead of throwing an exception
            throw new IllegalStateException("Cannot publish processed event for payment that is not in completed status");
        }
        
        PaymentEvent event = new PaymentEvent(this, payment, PaymentEventType.PROCESSED);
        eventPublisher.publishEvent(event);
    }

    /**
     * Publishes a payment failed event with an error message.
     * This event should be published when a payment processing attempt has failed.
     *
     * @param payment the payment that failed
     * @param errorMessage the reason for the failure
     */
    public void publishPaymentFailed(Payment payment, String errorMessage) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when publishing failed event");
        }
        
        if (errorMessage == null || errorMessage.trim().isEmpty()) {
            // TODO: Consider if we should set a default message instead of throwing an exception
            throw new IllegalArgumentException("Error message cannot be null or empty for failed payment event");
        }
        
        // Create a PaymentFailedEvent that extends PaymentEvent with error message
        PaymentFailedEvent event = new PaymentFailedEvent(this, payment, errorMessage);
        eventPublisher.publishEvent(event);
    }

    /**
     * Publishes a payment refunded event.
     * This event should be published when a payment has been refunded, either partially or fully.
     *
     * @param payment the payment that was refunded
     * @param amount the amount that was refunded
     */
    public void publishPaymentRefunded(Payment payment, BigDecimal amount) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null when publishing refunded event");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive");
        }
        
        // Validate that refund amount doesn't exceed payment amount
        if (amount.compareTo(payment.getAmount()) > 0) {
            // FIXME: This validation might not be necessary if partial refunds are stored cumulatively
            throw new IllegalArgumentException("Refund amount cannot exceed payment amount");
        }
        
        PaymentRefundedEvent event = new PaymentRefundedEvent(this, payment, amount);
        eventPublisher.publishEvent(event);
    }

    /**
     * Inner class representing a payment failed event with an error message.
     */
    private static class PaymentFailedEvent extends PaymentEvent {
        private static final long serialVersionUID = 1L;
        
        private final String errorMessage;
        
        public PaymentFailedEvent(Object source, Payment payment, String errorMessage) {
            super(source, payment, PaymentEventType.FAILED);
            this.errorMessage = errorMessage;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
    
    /**
     * Inner class representing a payment refunded event with a refund amount.
     */
    private static class PaymentRefundedEvent extends PaymentEvent {
        private static final long serialVersionUID = 1L;
        
        private final BigDecimal refundAmount;
        
        public PaymentRefundedEvent(Object source, Payment payment, BigDecimal refundAmount) {
            super(source, payment, PaymentEventType.REFUNDED);
            this.refundAmount = refundAmount;
        }
        
        public BigDecimal getRefundAmount() {
            return refundAmount;
        }
    }
}