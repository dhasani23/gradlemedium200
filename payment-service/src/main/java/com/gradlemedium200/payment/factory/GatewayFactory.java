package com.gradlemedium200.payment.factory;

import com.gradlemedium200.payment.api.PaymentGateway;
import com.gradlemedium200.payment.gateway.PayPalGateway;
import com.gradlemedium200.payment.gateway.StripeGateway;
import com.gradlemedium200.payment.model.PaymentMethod;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Factory class that creates appropriate payment gateway instances based on payment method.
 * 
 * This factory manages the available payment gateways and provides methods to retrieve
 * the appropriate gateway for a given payment method or by gateway name. It also allows
 * for registering additional gateways at runtime.
 */
@Component
public class GatewayFactory {
    
    private static final Logger logger = LoggerFactory.getLogger(GatewayFactory.class);
    
    /**
     * PayPal gateway implementation
     */
    private final PayPalGateway paypalGateway;
    
    /**
     * Stripe gateway implementation
     */
    private final StripeGateway stripeGateway;
    
    /**
     * Map of gateway names to gateway implementations
     */
    private final Map<String, PaymentGateway> gatewayMap = new HashMap<>();
    
    /**
     * Constructor with required dependencies.
     *
     * @param paypalGateway PayPal gateway implementation
     * @param stripeGateway Stripe gateway implementation
     */
    @Autowired
    public GatewayFactory(PayPalGateway paypalGateway, StripeGateway stripeGateway) {
        this.paypalGateway = paypalGateway;
        this.stripeGateway = stripeGateway;
        
        initializeGateways();
    }
    
    /**
     * Initialize the gateway map with available payment gateways.
     * This method is called during construction and registers the default gateways.
     */
    @PostConstruct
    private void initializeGateways() {
        // Register default gateways
        registerGateway(paypalGateway);
        registerGateway(stripeGateway);
        
        logger.info("Gateway factory initialized with {} gateways", gatewayMap.size());
    }
    
    /**
     * Returns the appropriate gateway for the given payment method.
     * If multiple gateways support the payment method, returns the first available one.
     *
     * @param paymentMethod The payment method for which to find a gateway
     * @return The appropriate payment gateway for the payment method, or null if no gateway supports the method
     */
    public PaymentGateway getGatewayForPaymentMethod(PaymentMethod paymentMethod) {
        logger.debug("Finding gateway for payment method: {}", paymentMethod);
        
        if (paymentMethod == null) {
            logger.warn("Null payment method provided to gateway factory");
            return null;
        }
        
        // Find the first gateway that supports the given payment method
        Optional<PaymentGateway> gateway = gatewayMap.values().stream()
                .filter(g -> g.supportsPaymentMethod(paymentMethod))
                .findFirst();
        
        if (gateway.isPresent()) {
            PaymentGateway selectedGateway = gateway.get();
            logger.debug("Selected gateway {} for payment method {}", 
                       selectedGateway.getGatewayName(), paymentMethod);
            return selectedGateway;
        }
        
        logger.warn("No gateway found supporting payment method: {}", paymentMethod);
        return null;
    }
    
    /**
     * Alias for getGatewayForPaymentMethod to maintain compatibility.
     *
     * @param paymentMethod The payment method for which to find a gateway
     * @return The appropriate payment gateway for the payment method, or null if no gateway supports the method
     */
    public PaymentGateway getGateway(PaymentMethod paymentMethod) {
        return getGatewayForPaymentMethod(paymentMethod);
    }
    
    /**
     * Returns a gateway by its name.
     *
     * @param gatewayName The name of the gateway to retrieve
     * @return The payment gateway with the given name, or null if not found
     */
    public PaymentGateway getGatewayByName(String gatewayName) {
        logger.debug("Finding gateway by name: {}", gatewayName);
        
        if (gatewayName == null || gatewayName.isEmpty()) {
            logger.warn("Empty gateway name provided");
            return null;
        }
        
        PaymentGateway gateway = gatewayMap.get(gatewayName);
        
        if (gateway == null) {
            logger.warn("No gateway found with name: {}", gatewayName);
        }
        
        return gateway;
    }
    
    /**
     * Registers a new gateway in the factory.
     * If a gateway with the same name already exists, it will be replaced.
     *
     * @param gateway The payment gateway to register
     */
    public void registerGateway(PaymentGateway gateway) {
        if (gateway == null) {
            logger.warn("Attempt to register null gateway");
            return;
        }
        
        String gatewayName = gateway.getGatewayName();
        
        if (gatewayName == null || gatewayName.isEmpty()) {
            logger.warn("Gateway has invalid name: {}", gatewayName);
            return;
        }
        
        boolean isReplacing = gatewayMap.containsKey(gatewayName);
        gatewayMap.put(gatewayName, gateway);
        
        if (isReplacing) {
            logger.info("Replaced existing gateway with name: {}", gatewayName);
        } else {
            logger.info("Registered new gateway with name: {}", gatewayName);
        }
        
        // TODO: Add gateway registration event publishing so other services can be notified
    }
    
    /**
     * Gets the number of registered gateways.
     *
     * @return The number of registered gateways
     */
    public int getGatewayCount() {
        return gatewayMap.size();
    }
    
    /**
     * Checks if a gateway with the given name is registered.
     *
     * @param gatewayName The name of the gateway to check
     * @return true if a gateway with the given name is registered, false otherwise
     */
    public boolean hasGateway(String gatewayName) {
        return gatewayMap.containsKey(gatewayName);
    }
    
    /**
     * Returns all registered gateways.
     *
     * @return Map of gateway names to gateway implementations
     */
    public Map<String, PaymentGateway> getAllGateways() {
        // Return a copy of the map to prevent modification
        return new HashMap<>(gatewayMap);
    }
    
    /**
     * Removes a gateway with the specified name from the factory.
     * 
     * @param gatewayName The name of the gateway to remove
     * @return true if gateway was removed, false if not found
     */
    public boolean removeGateway(String gatewayName) {
        if (gatewayName == null || gatewayName.isEmpty()) {
            return false;
        }
        
        // FIXME: Consider if removing core gateways should be allowed
        PaymentGateway removed = gatewayMap.remove(gatewayName);
        
        if (removed != null) {
            logger.info("Removed gateway with name: {}", gatewayName);
            return true;
        } else {
            logger.debug("Gateway not found for removal: {}", gatewayName);
            return false;
        }
    }
}