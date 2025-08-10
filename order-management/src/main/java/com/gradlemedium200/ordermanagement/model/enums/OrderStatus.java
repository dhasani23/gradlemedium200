package com.gradlemedium200.ordermanagement.model.enums;

/**
 * Enumeration of possible order statuses in the order lifecycle.
 * This enum represents the different states an order can be in throughout its lifecycle,
 * from creation to completion or cancellation.
 */
public enum OrderStatus {
    
    /**
     * Order has been created but not yet processed
     */
    CREATED,
    
    /**
     * Order is awaiting payment
     */
    PAYMENT_PENDING,
    
    /**
     * Payment for the order has been confirmed
     */
    PAYMENT_CONFIRMED,
    
    /**
     * Order is being processed
     */
    PROCESSING,
    
    /**
     * Order has been packed and is ready for shipping
     */
    PACKED,
    
    /**
     * Order has been shipped
     */
    SHIPPED,
    
    /**
     * Order has been delivered to the customer
     */
    DELIVERED,
    
    /**
     * Order has been cancelled
     */
    CANCELLED,
    
    /**
     * Order has been returned by the customer
     */
    RETURNED,
    
    /**
     * Order has been refunded
     */
    REFUNDED;
    
    /**
     * Checks if this status represents a terminal state in the order lifecycle.
     * Terminal states are those from which no further status changes are expected
     * under normal circumstances.
     * 
     * @return true if the status is a terminal state, false otherwise
     */
    public boolean isTerminalState() {
        // Terminal states are those that represent the end of the order lifecycle
        // Either successful completion (DELIVERED), negative outcome (CANCELLED),
        // or post-delivery processes that end the lifecycle (RETURNED, REFUNDED)
        switch (this) {
            case DELIVERED:
            case CANCELLED:
            case RETURNED:
            case REFUNDED:
                return true;
            default:
                return false;
        }
    }
    
    /**
     * Determines if the status indicates an active order.
     * An active order is one that is still being processed and has not reached
     * a terminal state.
     * 
     * @return true if the order is active, false otherwise
     */
    public boolean isActive() {
        return !isTerminalState();
    }
    
    /**
     * Checks if the current status can transition to the given next status.
     * Implements business rules for valid status transitions in the order lifecycle.
     * 
     * @param nextStatus the status to transition to
     * @return true if the transition is allowed, false otherwise
     */
    public boolean canTransitionTo(OrderStatus nextStatus) {
        // Prevent transitions from terminal states
        if (isTerminalState()) {
            // FIXME: Consider if some terminal states should allow limited transitions
            // e.g., DELIVERED → RETURNED might be valid
            return false;
        }
        
        // TODO: Implement more sophisticated transition rules based on business requirements
        
        switch (this) {
            case CREATED:
                // Can only move to payment pending or cancelled
                return nextStatus == PAYMENT_PENDING || nextStatus == CANCELLED;
                
            case PAYMENT_PENDING:
                // Can move to payment confirmed or cancelled
                return nextStatus == PAYMENT_CONFIRMED || nextStatus == CANCELLED;
                
            case PAYMENT_CONFIRMED:
                // Can move to processing or cancelled
                return nextStatus == PROCESSING || nextStatus == CANCELLED;
                
            case PROCESSING:
                // Can move to packed or cancelled
                return nextStatus == PACKED || nextStatus == CANCELLED;
                
            case PACKED:
                // Can move to shipped or cancelled
                return nextStatus == SHIPPED || nextStatus == CANCELLED;
                
            case SHIPPED:
                // Can move to delivered or returned
                return nextStatus == DELIVERED || nextStatus == RETURNED;
                
            case DELIVERED:
                // Can move to returned
                return nextStatus == RETURNED;
                
            case RETURNED:
                // Can move to refunded
                return nextStatus == REFUNDED;
                
            default:
                return false;
        }
    }
}