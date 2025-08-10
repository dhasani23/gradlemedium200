package com.gradlemedium200.payment.factory;

import com.gradlemedium200.payment.api.PaymentStrategy;
import com.gradlemedium200.payment.model.Payment;
import com.gradlemedium200.payment.model.PaymentMethod;
import com.gradlemedium200.payment.strategy.DefaultPaymentStrategy;
import com.gradlemedium200.payment.strategy.RetryPaymentStrategy;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Factory that creates appropriate payment strategy based on payment details and configuration.
 * 
 * This factory implements the Factory pattern to provide the appropriate payment strategy
 * for processing payments based on payment method, configuration and runtime requirements.
 * 
 * It manages the creation and configuration of different payment strategy implementations
 * and provides a central point for strategy selection logic.
 */
@Component
public class PaymentStrategyFactory {
    
    private static final Logger LOGGER = Logger.getLogger(PaymentStrategyFactory.class.getName());
    
    /**
     * Default payment strategy implementation
     */
    private final DefaultPaymentStrategy defaultStrategy;
    
    /**
     * Retry payment strategy implementation
     */
    private final RetryPaymentStrategy retryStrategy;
    
    /**
     * Map of payment methods to specialized strategies
     */
    private final Map<PaymentMethod, PaymentStrategy> strategyMap;
    
    /**
     * Constructor for PaymentStrategyFactory
     * 
     * @param defaultStrategy Default payment strategy implementation
     * @param retryStrategy Retry payment strategy implementation
     */
    public PaymentStrategyFactory(DefaultPaymentStrategy defaultStrategy, RetryPaymentStrategy retryStrategy) {
        if (defaultStrategy == null) {
            throw new IllegalArgumentException("DefaultPaymentStrategy cannot be null");
        }
        if (retryStrategy == null) {
            throw new IllegalArgumentException("RetryPaymentStrategy cannot be null");
        }
        
        this.defaultStrategy = defaultStrategy;
        this.retryStrategy = retryStrategy;
        this.strategyMap = new HashMap<>();
        
        // Initialize with any default specialized strategies
        // Note: More specialized strategies can be registered later through registerStrategy method
    }
    
    /**
     * Gets the appropriate strategy for processing a payment.
     * The strategy selection is based on:
     * 1. Payment method - specialized strategies may exist for certain methods
     * 2. Retry flag - determines whether to use the retry strategy
     * 3. Payment attributes - special handling may be required based on payment details
     * 
     * @param payment The payment to be processed
     * @param enableRetry Whether to enable retry logic for this payment
     * @return The selected payment strategy
     * @throws IllegalArgumentException If the payment is null or has an unsupported payment method
     */
    public PaymentStrategy getStrategyForPayment(Payment payment, boolean enableRetry) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        
        PaymentMethod paymentMethod = payment.getPaymentMethod();
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        
        LOGGER.fine("Selecting strategy for payment method: " + paymentMethod + ", retry enabled: " + enableRetry);
        
        // First check if retry is requested and the method is supported by retry strategy
        if (enableRetry && retryStrategy.supportsPaymentMethod(paymentMethod)) {
            LOGGER.fine("Using retry strategy for payment ID: " + payment.getId());
            return retryStrategy;
        }
        
        // Next check if there's a specialized strategy for this payment method
        PaymentStrategy specializedStrategy = strategyMap.get(paymentMethod);
        if (specializedStrategy != null) {
            LOGGER.fine("Using specialized strategy for payment method: " + paymentMethod);
            return specializedStrategy;
        }
        
        // Check if the default strategy supports this payment method
        if (defaultStrategy.supportsPaymentMethod(paymentMethod)) {
            LOGGER.fine("Using default strategy for payment method: " + paymentMethod);
            return defaultStrategy;
        }
        
        // If we get here, there's no suitable strategy for this payment method
        LOGGER.warning("No suitable strategy found for payment method: " + paymentMethod);
        throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
    }
    
    /**
     * Registers a specialized strategy for a specific payment method.
     * This allows for custom strategy implementations to be added to the factory
     * at runtime, providing extensibility for new payment methods or specialized 
     * handling of existing methods.
     * 
     * @param paymentMethod The payment method to associate with the strategy
     * @param strategy The payment strategy implementation
     * @throws IllegalArgumentException If either parameter is null or if the strategy
     *         doesn't support the specified payment method
     */
    public void registerStrategy(PaymentMethod paymentMethod, PaymentStrategy strategy) {
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        if (strategy == null) {
            throw new IllegalArgumentException("PaymentStrategy cannot be null");
        }
        
        // Verify that the strategy actually supports this payment method
        if (!strategy.supportsPaymentMethod(paymentMethod)) {
            throw new IllegalArgumentException(
                "Strategy " + strategy.getClass().getSimpleName() + 
                " does not support payment method " + paymentMethod
            );
        }
        
        // Register the strategy
        LOGGER.info("Registering " + strategy.getClass().getSimpleName() + 
                   " for payment method " + paymentMethod);
        
        strategyMap.put(paymentMethod, strategy);
    }
    
    /**
     * Gets the default payment strategy
     * 
     * @return The default payment strategy
     */
    protected DefaultPaymentStrategy getDefaultStrategy() {
        return defaultStrategy;
    }
    
    /**
     * Gets the retry payment strategy
     * 
     * @return The retry payment strategy
     */
    protected RetryPaymentStrategy getRetryStrategy() {
        return retryStrategy;
    }
    
    /**
     * Gets an unmodifiable view of the strategy map
     * 
     * @return The strategy map
     */
    protected Map<PaymentMethod, PaymentStrategy> getStrategyMap() {
        return new HashMap<>(strategyMap);
    }
    
    // FIXME: Add thread safety for strategy registration in multi-threaded environments
    
    // TODO: Consider adding strategy unregistration method for complete management
    // TODO: Add support for strategy prioritization when multiple strategies could apply
}