package com.gradlemedium200.ordermanagement.service.impl;

import com.gradlemedium200.ordermanagement.dto.ShippingInfoDTO;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.ShippingInfo;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import com.gradlemedium200.ordermanagement.repository.ShippingInfoRepository;
import com.gradlemedium200.ordermanagement.service.OrderService;
import com.gradlemedium200.ordermanagement.service.ShippingService;
import com.gradlemedium200.ordermanagement.exception.OrderManagementException;
import com.gradlemedium200.ordermanagement.exception.OrderNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of the ShippingService interface that manages shipping options and calculations.
 * This service provides functionality related to shipping costs, shipping methods, and tracking
 * information for orders.
 */
@Service
public class ShippingServiceImpl implements ShippingService {

    private static final Logger logger = LoggerFactory.getLogger(ShippingServiceImpl.class);
    
    // Configuration for shipping rates by method and weight tiers
    private static final Map<ShippingMethod, BigDecimal> BASE_SHIPPING_RATES = new EnumMap<>(ShippingMethod.class);
    private static final Map<String, Set<ShippingMethod>> COUNTRY_SHIPPING_METHODS = new HashMap<>();
    private static final BigDecimal WEIGHT_TIER_INCREMENT = new BigDecimal("0.5");
    
    static {
        // Initialize base shipping rates
        BASE_SHIPPING_RATES.put(ShippingMethod.STANDARD, new BigDecimal("5.99"));
        BASE_SHIPPING_RATES.put(ShippingMethod.EXPRESS, new BigDecimal("12.99"));
        BASE_SHIPPING_RATES.put(ShippingMethod.NEXT_DAY, new BigDecimal("19.99"));
        BASE_SHIPPING_RATES.put(ShippingMethod.SAME_DAY, new BigDecimal("24.99"));
        BASE_SHIPPING_RATES.put(ShippingMethod.PICKUP, BigDecimal.ZERO);
        
        // Initialize available shipping methods by country
        // Default shipping methods available for most countries
        Set<ShippingMethod> standardMethods = EnumSet.of(
                ShippingMethod.STANDARD,
                ShippingMethod.EXPRESS
        );
        
        // US has all shipping methods available
        Set<ShippingMethod> usMethods = EnumSet.allOf(ShippingMethod.class);
        
        // Canada has standard, express, and next-day
        Set<ShippingMethod> canadaMethods = EnumSet.of(
                ShippingMethod.STANDARD,
                ShippingMethod.EXPRESS,
                ShippingMethod.NEXT_DAY,
                ShippingMethod.PICKUP
        );
        
        // Populate the country map
        COUNTRY_SHIPPING_METHODS.put("US", usMethods);
        COUNTRY_SHIPPING_METHODS.put("CA", canadaMethods);
        
        // Default for any country not specifically configured
        COUNTRY_SHIPPING_METHODS.put("DEFAULT", standardMethods);
    }
    
    private final ShippingInfoRepository shippingInfoRepository;
    private final OrderService orderService;
    
    /**
     * Constructs a ShippingServiceImpl with required dependencies.
     *
     * @param shippingInfoRepository repository for shipping information operations
     * @param orderService service for order operations
     */
    @Autowired
    public ShippingServiceImpl(ShippingInfoRepository shippingInfoRepository, OrderService orderService) {
        this.shippingInfoRepository = shippingInfoRepository;
        this.orderService = orderService;
    }
    
    /**
     * Calculates shipping cost based on cart contents and shipping method.
     * The calculation takes into account factors such as total weight, shipping method,
     * and destination country.
     *
     * @param cartId the ID of the shopping cart
     * @param shippingMethod the selected shipping method
     * @return the calculated shipping cost
     * @throws IllegalArgumentException if the cart doesn't exist or shipping method is not available
     */
    @Override
    public BigDecimal calculateShippingCost(Long cartId, ShippingMethod shippingMethod) {
        logger.debug("Calculating shipping cost for cart ID: {} with method: {}", cartId, shippingMethod);
        
        if (cartId == null) {
            throw new IllegalArgumentException("Cart ID cannot be null");
        }
        
        if (shippingMethod == null) {
            throw new IllegalArgumentException("Shipping method cannot be null");
        }
        
        // If pickup is selected, no shipping cost
        if (shippingMethod == ShippingMethod.PICKUP) {
            return BigDecimal.ZERO;
        }
        
        // Get base rate for the selected shipping method
        BigDecimal baseRate = BASE_SHIPPING_RATES.getOrDefault(shippingMethod, 
                new BigDecimal("9.99")); // Default rate if not found
        
        try {
            // In a real implementation, we would calculate the total weight and dimension
            // of items in the cart, and factor in distance to the shipping destination
            
            // TODO: Implement weight-based calculation using actual cart items
            // For now, simulate a weight and dimension calculation based on cart ID
            BigDecimal estimatedWeight = simulateCartWeight(cartId);
            BigDecimal weightFactor = calculateWeightFactor(estimatedWeight);
            
            // Apply weight factor to base rate
            BigDecimal shippingCost = baseRate.multiply(weightFactor)
                    .setScale(2, BigDecimal.ROUND_HALF_UP);
            
            logger.debug("Calculated shipping cost: {} for cart ID: {}", shippingCost, cartId);
            return shippingCost;
            
        } catch (Exception e) {
            logger.error("Error calculating shipping cost", e);
            // Return the base rate if calculation fails
            return baseRate;
        }
    }
    
    /**
     * Calculates shipping cost based on order amount and shipping method.
     * This is an overloaded version that accepts order amount instead of cart ID.
     *
     * @param amount the order amount
     * @param shippingMethod the selected shipping method
     * @return the calculated shipping cost
     */
    @Override
    public BigDecimal calculateShippingCost(BigDecimal amount, ShippingMethod shippingMethod) {
        logger.debug("Calculating shipping cost for order amount: {} with method: {}", amount, shippingMethod);
        
        if (amount == null) {
            throw new IllegalArgumentException("Order amount cannot be null");
        }
        
        if (shippingMethod == null) {
            throw new IllegalArgumentException("Shipping method cannot be null");
        }
        
        // If pickup is selected, no shipping cost
        if (shippingMethod == ShippingMethod.PICKUP) {
            return BigDecimal.ZERO;
        }
        
        // Get base rate for the selected shipping method
        BigDecimal baseRate = BASE_SHIPPING_RATES.getOrDefault(shippingMethod, 
                new BigDecimal("9.99")); // Default rate if not found
        
        // Apply threshold-based discounts
        if (amount.compareTo(new BigDecimal("100")) > 0) {
            // Orders over $100 get a 25% discount on shipping
            return baseRate.multiply(new BigDecimal("0.75")).setScale(2, BigDecimal.ROUND_HALF_UP);
        } else if (amount.compareTo(new BigDecimal("50")) > 0) {
            // Orders over $50 get a 10% discount on shipping
            return baseRate.multiply(new BigDecimal("0.90")).setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        
        return baseRate;
    }
    
    /**
     * Returns list of shipping methods available for the specified country.
     *
     * @param countryCode ISO country code (2-letter code, e.g., "US", "CA", "UK")
     * @return list of available shipping methods for the country
     * @throws IllegalArgumentException if the country code is invalid
     */
    @Override
    public List<ShippingMethod> getAvailableShippingMethods(String countryCode) {
        logger.debug("Getting available shipping methods for country: {}", countryCode);
        
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }
        
        // Normalize country code to uppercase
        String normalizedCountryCode = countryCode.trim().toUpperCase();
        
        // Get available methods for the country, or use default if not specifically configured
        Set<ShippingMethod> availableMethods = COUNTRY_SHIPPING_METHODS.getOrDefault(
                normalizedCountryCode, 
                COUNTRY_SHIPPING_METHODS.get("DEFAULT"));
        
        return new ArrayList<>(availableMethods);
    }
    
    /**
     * Creates shipping information for an order.
     *
     * @param orderId the ID of the order to associate shipping information with
     * @param shippingInfoDTO data transfer object containing shipping details
     * @return the created shipping information entity
     * @throws IllegalArgumentException if the order doesn't exist or shipping information is invalid
     * @throws IllegalStateException if the order already has shipping information associated with it
     */
    @Override
    @Transactional
    public ShippingInfo createShippingInfo(String orderId, ShippingInfoDTO shippingInfoDTO) {
        logger.debug("Creating shipping info for order ID: {}", orderId);
        
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        
        if (shippingInfoDTO == null) {
            throw new IllegalArgumentException("Shipping information cannot be null");
        }
        
        // Check if order exists
        Order order = orderService.getOrderById(orderId);
        
        // Check if shipping info already exists for this order
        if (shippingInfoRepository.existsByOrderOrderId(orderId)) {
            throw new IllegalStateException("Shipping information already exists for order: " + orderId);
        }
        
        // Validate shipping method is available for the country
        if (!isShippingMethodAvailable(shippingInfoDTO.getShippingMethod(), shippingInfoDTO.getCountry())) {
            throw new IllegalArgumentException(
                    "Shipping method " + shippingInfoDTO.getShippingMethod() + 
                    " is not available for country " + shippingInfoDTO.getCountry());
        }
        
        // Create new shipping info entity
        ShippingInfo shippingInfo = new ShippingInfo();
        shippingInfo.setOrder(order);
        shippingInfo.setRecipientName(shippingInfoDTO.getRecipientName());
        shippingInfo.setAddressLine1(shippingInfoDTO.getAddressLine1());
        shippingInfo.setAddressLine2(shippingInfoDTO.getAddressLine2());
        shippingInfo.setCity(shippingInfoDTO.getCity());
        shippingInfo.setState(shippingInfoDTO.getState());
        shippingInfo.setPostalCode(shippingInfoDTO.getPostalCode());
        shippingInfo.setCountry(shippingInfoDTO.getCountry());
        shippingInfo.setPhoneNumber(shippingInfoDTO.getPhoneNumber());
        shippingInfo.setShippingMethod(shippingInfoDTO.getShippingMethod());
        
        // If tracking info is provided, set it
        if (shippingInfoDTO.getTrackingNumber() != null && !shippingInfoDTO.getTrackingNumber().isEmpty()) {
            shippingInfo.setTrackingNumber(shippingInfoDTO.getTrackingNumber());
        }
        
        // Calculate estimated delivery date if not provided
        LocalDate estimatedDeliveryDate = shippingInfoDTO.getEstimatedDeliveryDate();
        if (estimatedDeliveryDate == null) {
            estimatedDeliveryDate = estimateDeliveryDate(shippingInfoDTO.getShippingMethod(), shippingInfoDTO.getCountry());
            shippingInfo.setEstimatedDeliveryDate(estimatedDeliveryDate);
        } else {
            shippingInfo.setEstimatedDeliveryDate(estimatedDeliveryDate);
        }
        
        // Save to repository
        ShippingInfo savedShippingInfo = shippingInfoRepository.save(shippingInfo);
        logger.info("Created shipping info for order ID: {} with ID: {}", orderId, savedShippingInfo.getId());
        
        return savedShippingInfo;
    }
    
    /**
     * Updates tracking information for an order's shipment.
     *
     * @param orderId the ID of the order to update tracking for
     * @param trackingNumber the carrier's tracking number for the shipment
     * @param estimatedDeliveryDate the estimated date of delivery
     * @return the updated shipping information entity
     * @throws IllegalArgumentException if the order or shipping information doesn't exist
     * @throws IllegalArgumentException if tracking number is null/empty or delivery date is invalid
     * @throws IllegalStateException if the order has not been shipped yet
     */
    @Override
    @Transactional
    public ShippingInfo updateTrackingInformation(String orderId, String trackingNumber, LocalDate estimatedDeliveryDate) {
        logger.debug("Updating tracking info for order ID: {} with tracking number: {}", orderId, trackingNumber);
        
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Tracking number cannot be null or empty");
        }
        
        if (estimatedDeliveryDate == null) {
            throw new IllegalArgumentException("Estimated delivery date cannot be null");
        }
        
        if (estimatedDeliveryDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Estimated delivery date cannot be in the past");
        }
        
        // Check if order exists and has been shipped
        Order order = orderService.getOrderById(orderId);
        if (order.getOrderStatus() != OrderStatus.SHIPPED && 
            order.getOrderStatus() != OrderStatus.PACKED) {
            throw new IllegalStateException(
                    "Cannot update tracking information for order in status: " + order.getOrderStatus());
        }
        
        // Find shipping info for the order
        ShippingInfo shippingInfo = shippingInfoRepository.findByOrderOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("No shipping information found for order: " + orderId));
        
        // Update tracking information
        shippingInfo.updateTrackingInfo(trackingNumber, estimatedDeliveryDate);
        
        // If the order is in PACKED status, update it to SHIPPED
        if (order.getOrderStatus() == OrderStatus.PACKED) {
            orderService.updateOrderStatus(orderId, OrderStatus.SHIPPED);
        }
        
        // Save updated shipping info
        ShippingInfo updatedShippingInfo = shippingInfoRepository.save(shippingInfo);
        logger.info("Updated tracking info for order ID: {} with tracking number: {}", 
                orderId, trackingNumber);
        
        return updatedShippingInfo;
    }
    
    /**
     * Validates whether a shipping method is available for the specified destination.
     *
     * @param shippingMethod the shipping method to validate
     * @param countryCode the destination country code
     * @return true if the shipping method is available, false otherwise
     * @throws IllegalArgumentException if the country code is invalid
     */
    @Override
    public boolean isShippingMethodAvailable(ShippingMethod shippingMethod, String countryCode) {
        logger.debug("Checking if shipping method {} is available for country {}", shippingMethod, countryCode);
        
        if (shippingMethod == null) {
            throw new IllegalArgumentException("Shipping method cannot be null");
        }
        
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }
        
        // Normalize country code
        String normalizedCountryCode = countryCode.trim().toUpperCase();
        
        // Get available shipping methods for the country
        Set<ShippingMethod> availableMethods = COUNTRY_SHIPPING_METHODS.getOrDefault(
                normalizedCountryCode, 
                COUNTRY_SHIPPING_METHODS.get("DEFAULT"));
        
        return availableMethods.contains(shippingMethod);
    }
    
    /**
     * Estimates delivery date based on shipping method and destination.
     *
     * @param shippingMethod the shipping method selected
     * @param countryCode the destination country code
     * @return the estimated delivery date
     * @throws IllegalArgumentException if the shipping method or country code is invalid
     */
    @Override
    public LocalDate estimateDeliveryDate(ShippingMethod shippingMethod, String countryCode) {
        logger.debug("Estimating delivery date for method {} to country {}", shippingMethod, countryCode);
        
        if (shippingMethod == null) {
            throw new IllegalArgumentException("Shipping method cannot be null");
        }
        
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Country code cannot be null or empty");
        }
        
        LocalDate today = LocalDate.now();
        
        // For pickup, delivery date is today (available for pickup)
        if (shippingMethod == ShippingMethod.PICKUP) {
            return today;
        }
        
        // Get the base estimated days from the shipping method
        int estimatedDays = shippingMethod.getEstimatedDays();
        
        // For non-US destinations, add additional days
        String normalizedCountryCode = countryCode.trim().toUpperCase();
        if (!normalizedCountryCode.equals("US")) {
            // Add additional days for international shipping
            estimatedDays += getAdditionalDaysForInternationalShipping(normalizedCountryCode);
        }
        
        // Calculate the estimated delivery date
        LocalDate estimatedDate = today.plusDays(estimatedDays);
        
        // TODO: Implement more accurate delivery date estimation using carrier APIs
        // FIXME: This does not account for weekends and holidays
        
        return estimatedDate;
    }
    
    /**
     * Cancels shipping for an order that has been shipped but not delivered.
     *
     * @param orderId the ID of the order to cancel shipping for
     * @return true if cancellation was successful, false otherwise
     * @throws IllegalArgumentException if the order or shipping information doesn't exist
     * @throws IllegalStateException if the order has already been delivered
     */
    @Override
    @Transactional
    public boolean cancelShipping(String orderId) {
        logger.debug("Attempting to cancel shipping for order ID: {}", orderId);
        
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        
        // Check if order exists
        Order order = orderService.getOrderById(orderId);
        
        // Verify order status is appropriate for cancellation
        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel shipping for already delivered order");
        }
        
        // Find shipping info for the order
        ShippingInfo shippingInfo = shippingInfoRepository.findByOrderOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("No shipping information found for order: " + orderId));
        
        // FIXME: Currently only marks shipping as cancelled in our system, doesn't integrate with carrier APIs
        try {
            // In a real implementation, this would call carrier APIs to cancel the shipment
            logger.info("Shipping cancellation for order ID: {} with tracking number: {} marked in system",
                    orderId, shippingInfo.getTrackingNumber());
            
            // Update order status
            orderService.updateOrderStatus(orderId, OrderStatus.CANCELLED);
            
            return true;
        } catch (Exception e) {
            logger.error("Failed to cancel shipping for order ID: {}", orderId, e);
            return false;
        }
    }
    
    /**
     * Simulates calculating the total weight of items in a cart.
     * In a real implementation, this would fetch the cart items and calculate actual weight.
     *
     * @param cartId the ID of the shopping cart
     * @return the estimated total weight in kilograms
     */
    private BigDecimal simulateCartWeight(Long cartId) {
        // For simulation purposes, derive a weight from the cart ID
        // In a real implementation, we would sum the weights of all items in the cart
        return new BigDecimal(cartId % 10 + 1).setScale(1, BigDecimal.ROUND_HALF_UP);
    }
    
    /**
     * Calculates a weight factor for shipping cost based on the total weight.
     *
     * @param weight the total weight in kilograms
     * @return the weight factor to apply to base shipping rate
     */
    private BigDecimal calculateWeightFactor(BigDecimal weight) {
        // Base factor is 1.0
        BigDecimal factor = BigDecimal.ONE;
        
        // For each weight tier increment (e.g., 0.5 kg), increase factor by 0.1
        if (weight.compareTo(BigDecimal.ONE) > 0) {
            BigDecimal additionalWeight = weight.subtract(BigDecimal.ONE);
            BigDecimal additionalTiers = additionalWeight.divide(WEIGHT_TIER_INCREMENT, 0, BigDecimal.ROUND_DOWN);
            BigDecimal additionalFactor = additionalTiers.multiply(new BigDecimal("0.1"));
            factor = factor.add(additionalFactor);
        }
        
        return factor;
    }
    
    /**
     * Determines additional delivery days for international shipping based on country.
     *
     * @param countryCode the country code
     * @return additional days to add to the base estimate
     */
    private int getAdditionalDaysForInternationalShipping(String countryCode) {
        // Simplified logic - in a real system this would be more sophisticated
        if (countryCode.equals("CA") || countryCode.equals("MX")) {
            // Neighboring countries
            return 2;
        } else if (countryCode.matches("^(GB|DE|FR|IT|ES)$")) {
            // Major European countries
            return 5;
        } else if (countryCode.matches("^(AU|JP|CN|IN)$")) {
            // Major Asian/Pacific countries
            return 7;
        } else {
            // Rest of the world
            return 10;
        }
    }
}