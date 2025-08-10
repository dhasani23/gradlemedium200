package com.gradlemedium200.ordermanagement.model.enums;

/**
 * Enumeration of available shipping methods.
 * Represents different shipping options that can be selected for an order.
 */
public enum ShippingMethod {
    /**
     * Standard shipping option with delivery in 5-7 business days.
     */
    STANDARD(7, "Standard shipping (5-7 business days)"),
    
    /**
     * Express shipping option with delivery in 2-3 business days.
     */
    EXPRESS(3, "Express shipping (2-3 business days)"),
    
    /**
     * Next day delivery option for quick shipping needs.
     */
    NEXT_DAY(1, "Next day delivery"),
    
    /**
     * Same day delivery option, available only in limited areas.
     */
    SAME_DAY(0, "Same day delivery (limited areas)"),
    
    /**
     * Option for customer to pick up the order from a store or warehouse.
     */
    PICKUP(0, "Customer pickup from store or warehouse");
    
    private final int estimatedDays;
    private final String description;
    
    /**
     * Constructor for ShippingMethod enum.
     *
     * @param estimatedDays the estimated number of days for delivery
     * @param description descriptive text for this shipping method
     */
    ShippingMethod(int estimatedDays, String description) {
        this.estimatedDays = estimatedDays;
        this.description = description;
    }
    
    /**
     * Returns the estimated number of days for delivery with this shipping method.
     *
     * @return the estimated number of days
     */
    public int getEstimatedDays() {
        return estimatedDays;
    }
    
    /**
     * Returns a descriptive text for this shipping method.
     *
     * @return the description text
     */
    public String getDescription() {
        return description;
    }
}