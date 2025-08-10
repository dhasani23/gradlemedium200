package com.gradlemedium200.ordermanagement.service;

import com.gradlemedium200.ordermanagement.model.ShippingInfo;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import com.gradlemedium200.ordermanagement.dto.ShippingInfoDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for shipping operations.
 * Provides methods for calculating shipping costs, retrieving available shipping methods,
 * creating shipping information for orders, and updating tracking information.
 */
public interface ShippingService {

    /**
     * Calculates shipping cost based on cart contents and shipping method.
     * The calculation takes into account factors such as:
     * - Total weight of items in cart
     * - Dimensions of items
     * - Selected shipping method
     * - Distance to destination (based on country code)
     * - Any special handling requirements
     *
     * @param cartId         the ID of the shopping cart
     * @param shippingMethod the selected shipping method
     * @return the calculated shipping cost
     * @throws IllegalArgumentException if the cart doesn't exist or shipping method is not available
     */
    BigDecimal calculateShippingCost(Long cartId, ShippingMethod shippingMethod);
    
    /**
     * Calculates shipping cost based on order amount and shipping method.
     * This is an overloaded version that accepts order amount instead of cart ID.
     *
     * @param amount         the order amount
     * @param shippingMethod the selected shipping method
     * @return the calculated shipping cost
     */
    BigDecimal calculateShippingCost(BigDecimal amount, ShippingMethod shippingMethod);
    
    /**
     * Returns list of shipping methods available for the specified country.
     * Different countries may have different shipping options available
     * based on service coverage, regulations, and carrier availability.
     * 
     * @param countryCode ISO country code (2-letter code, e.g., "US", "CA", "UK")
     * @return list of available shipping methods for the country
     * @throws IllegalArgumentException if the country code is invalid
     */
    List<ShippingMethod> getAvailableShippingMethods(String countryCode);
    
    /**
     * Creates shipping information for an order.
     * This method validates shipping details and associates them with the specified order.
     * 
     * @param orderId         the ID of the order to associate shipping information with
     * @param shippingInfoDTO data transfer object containing shipping details
     * @return the created shipping information entity
     * @throws IllegalArgumentException if the order doesn't exist or shipping information is invalid
     * @throws IllegalStateException if the order already has shipping information associated with it
     */
    ShippingInfo createShippingInfo(String orderId, ShippingInfoDTO shippingInfoDTO);
    
    /**
     * Updates tracking information for an order's shipment.
     * This method updates both the tracking number and estimated delivery date
     * for an order that has been shipped.
     * 
     * @param orderId               the ID of the order to update tracking for
     * @param trackingNumber        the carrier's tracking number for the shipment
     * @param estimatedDeliveryDate the estimated date of delivery
     * @return the updated shipping information entity
     * @throws IllegalArgumentException if the order or shipping information doesn't exist
     * @throws IllegalArgumentException if tracking number is null/empty or delivery date is invalid
     * @throws IllegalStateException if the order has not been shipped yet
     */
    ShippingInfo updateTrackingInformation(String orderId, String trackingNumber, LocalDate estimatedDeliveryDate);
    
    /**
     * Validates whether a shipping method is available for the specified destination.
     * 
     * @param shippingMethod the shipping method to validate
     * @param countryCode    the destination country code
     * @return true if the shipping method is available, false otherwise
     * @throws IllegalArgumentException if the country code is invalid
     */
    boolean isShippingMethodAvailable(ShippingMethod shippingMethod, String countryCode);
    
    /**
     * Estimates delivery date based on shipping method and destination.
     * 
     * @param shippingMethod the shipping method selected
     * @param countryCode    the destination country code
     * @return the estimated delivery date
     * @throws IllegalArgumentException if the shipping method or country code is invalid
     * 
     * TODO: Implement more accurate delivery date estimation using carrier APIs
     */
    LocalDate estimateDeliveryDate(ShippingMethod shippingMethod, String countryCode);
    
    /**
     * Cancels shipping for an order that has been shipped but not delivered.
     * This will attempt to cancel the shipment with the carrier if possible.
     * 
     * @param orderId the ID of the order to cancel shipping for
     * @return true if cancellation was successful, false otherwise
     * @throws IllegalArgumentException if the order or shipping information doesn't exist
     * @throws IllegalStateException if the order has already been delivered
     * 
     * FIXME: Currently only marks shipping as cancelled in our system, doesn't integrate with carrier APIs
     */
    boolean cancelShipping(String orderId);
}