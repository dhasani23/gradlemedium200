package com.gradlemedium200.ordermanagement.service.impl;

import com.gradlemedium200.ordermanagement.model.Discount;
import com.gradlemedium200.ordermanagement.model.enums.DiscountType;
import com.gradlemedium200.ordermanagement.repository.DiscountRepository;
import com.gradlemedium200.ordermanagement.service.DiscountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementation of the DiscountService interface that manages discount applications and calculations.
 * This service handles operations related to discounts including validation, calculation, and CRUD operations.
 */
@Service
public class DiscountServiceImpl implements DiscountService {

    private static final Logger logger = LoggerFactory.getLogger(DiscountServiceImpl.class);
    
    private final DiscountRepository discountRepository;
    
    @Autowired
    public DiscountServiceImpl(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    /**
     * Retrieves a discount by its unique code.
     *
     * @param discountCode the code of the discount to retrieve
     * @return the discount if found, null otherwise
     */
    @Override
    public Discount getDiscountByCode(String discountCode) {
        logger.debug("Retrieving discount with code: {}", discountCode);
        
        if (discountCode == null || discountCode.trim().isEmpty()) {
            logger.warn("Attempted to retrieve discount with null or empty code");
            return null;
        }
        
        Optional<Discount> discountOpt = discountRepository.findByCode(discountCode);
        return discountOpt.orElse(null);
    }

    /**
     * Validates if a discount is applicable to an order based on various criteria
     * such as expiration date, minimum order amount, and active status.
     *
     * @param discountCode the discount code to validate
     * @param orderAmount the order amount to check against minimum requirements
     * @return true if the discount is valid and can be applied, false otherwise
     */
    @Override
    public boolean validateDiscount(String discountCode, BigDecimal orderAmount) {
        logger.debug("Validating discount code: {} for order amount: {}", discountCode, orderAmount);
        
        if (discountCode == null || orderAmount == null) {
            logger.warn("Null discount code or order amount provided for validation");
            return false;
        }
        
        Discount discount = getDiscountByCode(discountCode);
        
        if (discount == null) {
            logger.warn("Discount with code {} not found", discountCode);
            return false;
        }
        
        // Check if discount is active
        if (!discount.isActive()) {
            logger.info("Discount {} is inactive", discountCode);
            return false;
        }
        
        // Check expiration date
        LocalDate today = LocalDate.now();
        if (discount.getExpirationDate() != null && today.isAfter(discount.getExpirationDate())) {
            logger.info("Discount {} has expired on {}", discountCode, discount.getExpirationDate());
            return false;
        }
        
        // Check minimum order amount if specified
        if (discount.getMinimumOrderAmount() != null && 
            orderAmount.compareTo(discount.getMinimumOrderAmount()) < 0) {
            logger.info("Order amount {} does not meet minimum requirement {} for discount {}", 
                        orderAmount, discount.getMinimumOrderAmount(), discountCode);
            return false;
        }
        
        // Check maximum usage if applicable
        if (discount.getMaxUsage() != null && discount.getCurrentUsage() >= discount.getMaxUsage()) {
            logger.info("Discount {} has reached maximum usage limit", discountCode);
            return false;
        }
        
        logger.debug("Discount {} is valid for the order", discountCode);
        return true;
    }

    /**
     * Calculates the discount amount for an order based on the discount type and value.
     *
     * @param discountCode the code of the discount to apply
     * @param orderAmount the original order amount
     * @return the calculated discount amount or zero if discount is not applicable
     */
    @Override
    public BigDecimal calculateDiscountAmount(String discountCode, BigDecimal orderAmount) {
        logger.debug("Calculating discount amount for code: {} and order amount: {}", discountCode, orderAmount);
        
        if (!validateDiscount(discountCode, orderAmount)) {
            return BigDecimal.ZERO;
        }
        
        Discount discount = getDiscountByCode(discountCode);
        BigDecimal discountAmount = BigDecimal.ZERO;
        
        try {
            if (DiscountType.PERCENTAGE.equals(discount.getType())) {
                // Calculate percentage discount
                discountAmount = orderAmount.multiply(discount.getValue().divide(new BigDecimal("100")));
                
                // Apply maximum discount if specified
                if (discount.getMaxDiscountAmount() != null && 
                    discountAmount.compareTo(discount.getMaxDiscountAmount()) > 0) {
                    discountAmount = discount.getMaxDiscountAmount();
                }
            } else if (DiscountType.FIXED.equals(discount.getType())) {
                // Apply fixed discount
                discountAmount = discount.getValue();
                
                // Ensure discount doesn't exceed order amount
                if (discountAmount.compareTo(orderAmount) > 0) {
                    discountAmount = orderAmount;
                }
            }
            // FIXME: Add handling for other discount types that might be added in the future
            
            logger.debug("Calculated discount amount: {} for order amount: {}", discountAmount, orderAmount);
        } catch (Exception e) {
            logger.error("Error calculating discount amount for code {}: {}", discountCode, e.getMessage(), e);
            return BigDecimal.ZERO;
        }
        
        return discountAmount;
    }

    /**
     * Creates a new discount in the system.
     *
     * @param discount the discount entity to create
     * @return the created discount with assigned ID
     */
    @Override
    public Discount createDiscount(Discount discount) {
        logger.debug("Creating new discount: {}", discount);
        
        if (discount == null) {
            logger.warn("Attempted to create null discount");
            throw new IllegalArgumentException("Discount cannot be null");
        }
        
        // Validate discount data
        validateDiscountData(discount);
        
        // Check if discount code already exists
        Optional<Discount> existingOpt = discountRepository.findByCode(discount.getCode());
        if (existingOpt.isPresent()) {
            logger.warn("Discount with code {} already exists", discount.getCode());
            throw new IllegalStateException("Discount code already exists: " + discount.getCode());
        }
        
        // Initialize usage counters and set active by default if not specified
        if (discount.getCurrentUsage() == null) {
            discount.setCurrentUsage(0);
        }
        
        if (discount.isActive() == null) {
            discount.setActive(true);
        }
        
        return discountRepository.save(discount);
    }

    /**
     * Updates an existing discount in the system.
     *
     * @param discount the discount with updated information
     * @return the updated discount entity
     */
    @Override
    public Discount updateDiscount(Discount discount) {
        logger.debug("Updating discount: {}", discount);
        
        if (discount == null || discount.getId() == null) {
            logger.warn("Attempted to update null discount or discount without ID");
            throw new IllegalArgumentException("Discount and discount ID cannot be null");
        }
        
        // Check if discount exists
        if (!discountRepository.existsById(discount.getId())) {
            logger.warn("Discount with ID {} not found for update", discount.getId());
            throw new IllegalStateException("Discount not found with ID: " + discount.getId());
        }
        
        // Validate discount data
        validateDiscountData(discount);
        
        // Preserve current usage data if not provided
        Optional<Discount> existingDiscountOpt = discountRepository.findById(discount.getId());
        if (existingDiscountOpt.isPresent() && discount.getCurrentUsage() == null) {
            Discount existingDiscount = existingDiscountOpt.get();
            discount.setCurrentUsage(existingDiscount.getCurrentUsage());
        }
        
        return discountRepository.save(discount);
    }

    /**
     * Deactivates a discount identified by its code.
     *
     * @param discountCode the code of the discount to deactivate
     */
    @Override
    public void deactivateDiscount(String discountCode) {
        logger.debug("Deactivating discount with code: {}", discountCode);
        
        if (discountCode == null || discountCode.trim().isEmpty()) {
            logger.warn("Attempted to deactivate discount with null or empty code");
            throw new IllegalArgumentException("Discount code cannot be null or empty");
        }
        
        Optional<Discount> discountOpt = discountRepository.findByCode(discountCode);
        
        if (!discountOpt.isPresent()) {
            logger.warn("Discount with code {} not found for deactivation", discountCode);
            throw new IllegalStateException("Discount not found with code: " + discountCode);
        }
        
        Discount discount = discountOpt.get();
        discount.setActive(false);
        discountRepository.save(discount);
        logger.info("Discount with code {} has been deactivated", discountCode);
    }
    
    /**
     * Helper method to validate discount data before creation or update.
     * 
     * @param discount the discount to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateDiscountData(Discount discount) {
        if (discount.getCode() == null || discount.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Discount code is required");
        }
        
        if (discount.getType() == null) {
            throw new IllegalArgumentException("Discount type is required");
        }
        
        if (discount.getValue() == null) {
            throw new IllegalArgumentException("Discount value is required");
        }
        
        // Validate percentage discounts
        if (DiscountType.PERCENTAGE.equals(discount.getType())) {
            if (discount.getValue().compareTo(BigDecimal.ZERO) < 0 || 
                discount.getValue().compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Percentage discount must be between 0 and 100");
            }
        }
        
        // Validate fixed discounts
        if (DiscountType.FIXED.equals(discount.getType()) && 
            discount.getValue().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fixed discount value must be non-negative");
        }
        
        // TODO: Add validation for other discount types
        
        // Validate dates if provided
        if (discount.getExpirationDate() != null && 
            discount.getExpirationDate().isBefore(LocalDate.now())) {
            logger.warn("Setting discount with past expiration date: {}", discount.getExpirationDate());
        }
    }
}