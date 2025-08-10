package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.model.PriceRule;
import com.gradlemedium200.productcatalog.model.Product;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for managing product pricing strategies.
 * 
 * This service handles the application of pricing rules to products,
 * calculating discounts, and managing price rule CRUD operations.
 */
public interface PricingService {
    
    /**
     * Calculates the final price for a product considering applicable discount rules.
     * 
     * The calculation takes into account:
     * - Product's base price
     * - Applicable price rules based on product, category, and global rules
     * - Quantity-based discounts (tiered pricing, bulk discounts)
     * - Current promotions and time-limited offers
     * 
     * @param product the product to calculate price for
     * @param quantity the quantity being purchased
     * @return the final calculated price after applying all applicable discounts
     */
    BigDecimal calculatePrice(Product product, int quantity);
    
    /**
     * Gets all pricing rules applicable to a product.
     * 
     * This includes:
     * - Rules directly linked to the product
     * - Rules linked to the product's category and parent categories
     * - Global rules not linked to any specific product or category
     * 
     * Rules are returned in order of priority (highest priority first).
     * 
     * @param product the product to get applicable rules for
     * @return list of applicable pricing rules sorted by priority
     */
    List<PriceRule> getApplicableRules(Product product);
    
    /**
     * Adds a new pricing rule to the system.
     * 
     * @param priceRule the pricing rule to add
     * @return the saved pricing rule with generated ID
     * @throws IllegalArgumentException if the rule parameters are invalid
     */
    PriceRule addPriceRule(PriceRule priceRule);
    
    /**
     * Updates an existing pricing rule.
     * 
     * @param priceRuleId the ID of the price rule to update
     * @param priceRule the new pricing rule data
     * @return the updated pricing rule
     * @throws javax.persistence.EntityNotFoundException if the price rule with given ID doesn't exist
     * @throws IllegalArgumentException if the rule parameters are invalid
     */
    PriceRule updatePriceRule(Long priceRuleId, PriceRule priceRule);
    
    /**
     * Deletes a pricing rule from the system.
     * 
     * @param priceRuleId the ID of the price rule to delete
     * @throws javax.persistence.EntityNotFoundException if the price rule with given ID doesn't exist
     */
    void deletePriceRule(Long priceRuleId);
    
    /**
     * Gets all pricing rules that apply to a specific product.
     * 
     * @param productId the ID of the product
     * @return list of pricing rules for the product
     * @throws javax.persistence.EntityNotFoundException if the product with given ID doesn't exist
     */
    List<PriceRule> getPriceRulesForProduct(Long productId);
    
    /**
     * Gets all pricing rules that apply to a specific category.
     * 
     * @param categoryId the ID of the category
     * @return list of pricing rules for the category
     * @throws javax.persistence.EntityNotFoundException if the category with given ID doesn't exist
     */
    List<PriceRule> getPriceRulesForCategory(Long categoryId);
}