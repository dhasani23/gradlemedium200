package com.gradlemedium200.ordermanagement.service;

import com.gradlemedium200.ordermanagement.model.Discount;

import java.math.BigDecimal;

/**
 * Service interface for discount operations.
 * 
 * This interface provides methods for managing discount codes in the system,
 * including retrieval, validation, calculation, creation, update, and deactivation
 * operations.
 */
public interface DiscountService {
    
    /**
     * Retrieves a discount by its code.
     * 
     * @param discountCode the code of the discount to retrieve
     * @return the Discount object if found
     * @throws com.gradlemedium200.ordermanagement.exception.OrderManagementException if discount not found
     */
    Discount getDiscountByCode(String discountCode);
    
    /**
     * Validates if a discount is applicable to an order.
     * 
     * Checks if the discount exists, is active, is within its validity period,
     * and if the order amount meets the minimum order requirement.
     * 
     * @param discountCode the code of the discount to validate
     * @param orderAmount the total amount of the order
     * @return true if the discount is valid and applicable, false otherwise
     */
    boolean validateDiscount(String discountCode, BigDecimal orderAmount);
    
    /**
     * Calculates the discount amount for an order.
     * 
     * @param discountCode the code of the discount to apply
     * @param orderAmount the total amount of the order
     * @return the calculated discount amount
     * @throws com.gradlemedium200.ordermanagement.exception.OrderManagementException if discount is not valid
     */
    BigDecimal calculateDiscountAmount(String discountCode, BigDecimal orderAmount);
    
    /**
     * Calculates the discount for an order.
     * Alias for calculateDiscountAmount for compatibility.
     * 
     * @param discountCode the code of the discount to apply
     * @param orderAmount the total amount of the order
     * @return the calculated discount amount
     * @throws com.gradlemedium200.ordermanagement.exception.OrderManagementException if discount is not valid
     */
    default BigDecimal calculateDiscount(String discountCode, BigDecimal orderAmount) {
        return calculateDiscountAmount(discountCode, orderAmount);
    }
    
    /**
     * Creates a new discount.
     * 
     * @param discount the discount object to create
     * @return the created discount with generated ID
     * @throws com.gradlemedium200.ordermanagement.exception.OrderManagementException if a discount with the same code already exists
     */
    Discount createDiscount(Discount discount);
    
    /**
     * Updates an existing discount.
     * 
     * @param discount the discount object with updated values
     * @return the updated discount
     * @throws com.gradlemedium200.ordermanagement.exception.OrderManagementException if discount not found
     */
    Discount updateDiscount(Discount discount);
    
    /**
     * Deactivates a discount.
     * 
     * @param discountCode the code of the discount to deactivate
     * @throws com.gradlemedium200.ordermanagement.exception.OrderManagementException if discount not found
     */
    void deactivateDiscount(String discountCode);
    
    // TODO: Add method to retrieve all active discounts for admin management
    
    // TODO: Add method to check if a user has already used a specific discount code
    
    // FIXME: Need to implement discount usage tracking and limits
}