package com.gradlemedium200.webapi.model.request;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

/**
 * Request DTO for updating order status
 */
public class OrderStatusRequest {
    
    @NotEmpty(message = "Order status is required")
    private String status;
    
    @Size(max = 500, message = "Status notes cannot exceed 500 characters")
    private String notes;
    
    /**
     * Default constructor
     */
    public OrderStatusRequest() {
    }
    
    /**
     * Constructor with status
     * 
     * @param status The new order status
     */
    public OrderStatusRequest(String status) {
        this.status = status;
    }
    
    /**
     * Constructor with status and notes
     * 
     * @param status The new order status
     * @param notes Optional notes about the status change
     */
    public OrderStatusRequest(String status, String notes) {
        this.status = status;
        this.notes = notes;
    }
    
    /**
     * Get the order status
     * 
     * @return The order status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set the order status
     * 
     * @param status The order status
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Get the status change notes
     * 
     * @return The notes
     */
    public String getNotes() {
        return notes;
    }
    
    /**
     * Set the status change notes
     * 
     * @param notes The notes
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }
}