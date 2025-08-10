package com.gradlemedium200.payment.event;

import java.time.LocalDateTime;

import com.gradlemedium200.payment.model.Payment;
import org.springframework.context.ApplicationEvent;

/**
 * Event class for payment status changes and notifications.
 * 
 * This class extends Spring's ApplicationEvent to provide event handling
 * for payment-related events throughout the application. It carries
 * information about a payment and the type of event that occurred.
 */
public class PaymentEvent extends ApplicationEvent {
    
    private static final long serialVersionUID = 1L;
    
    private final Payment payment;
    private final PaymentEventType eventType;
    private final LocalDateTime eventTimestamp;

    /**
     * Constructs a new PaymentEvent with the specified source, payment, event type and timestamp.
     * 
     * @param source    the object on which the event initially occurred
     * @param payment   the payment associated with this event
     * @param eventType the type of payment event
     */
    public PaymentEvent(Object source, Payment payment, PaymentEventType eventType) {
        super(source);
        this.payment = payment;
        this.eventType = eventType;
        this.eventTimestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a new PaymentEvent with the specified source, payment, event type and explicit timestamp.
     * 
     * @param source    the object on which the event initially occurred
     * @param payment   the payment associated with this event
     * @param eventType the type of payment event
     * @param timestamp the timestamp when the event occurred
     */
    public PaymentEvent(Object source, Payment payment, PaymentEventType eventType, LocalDateTime timestamp) {
        super(source);
        this.payment = payment;
        this.eventType = eventType;
        this.eventTimestamp = timestamp;
    }
    
    /**
     * Returns the payment associated with this event.
     * 
     * @return the payment associated with this event
     */
    public Payment getPayment() {
        return payment;
    }
    
    /**
     * Returns the type of this event.
     * 
     * @return the type of payment event
     */
    public PaymentEventType getEventType() {
        return eventType;
    }
    
    /**
     * Returns the timestamp when this event occurred.
     * 
     * @return the timestamp when this event occurred
     */
    public LocalDateTime getEventTimestamp() {
        return eventTimestamp;
    }
    
    @Override
    public String toString() {
        return "PaymentEvent{" +
                "payment=" + payment.getId() +
                ", eventType=" + eventType +
                ", eventTimestamp=" + eventTimestamp +
                '}';
    }
    
    // FIXME: Consider adding more specific methods for different event types
    // TODO: Add methods to get event-specific details based on eventType
}