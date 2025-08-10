package com.gradlemedium200.ordermanagement.model;

import com.gradlemedium200.core.model.BaseEntity;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entity containing shipping details for an order including address and shipping method.
 * This class represents the shipping information associated with a customer order,
 * including recipient details, delivery address, selected shipping method, and tracking information.
 */
@Entity
@Table(name = "shipping_info")
public class ShippingInfo extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "recipient_name", nullable = false)
    private String recipientName;

    @Column(name = "address_line_1", nullable = false)
    private String addressLine1;

    @Column(name = "address_line_2")
    private String addressLine2;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "state", nullable = false)
    private String state;

    @Column(name = "postal_code", nullable = false)
    private String postalCode;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipping_method", nullable = false)
    private ShippingMethod shippingMethod;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;
    
    @Column(name = "address")
    private String address;
    
    @Column(name = "zip_code")
    private String zipCode;

    /**
     * Default constructor required by JPA
     */
    public ShippingInfo() {
        // Required by JPA
    }

    /**
     * Constructor with required fields
     * 
     * @param order The order associated with this shipping information
     * @param recipientName Name of the recipient
     * @param addressLine1 First line of the shipping address
     * @param city City for the shipping address
     * @param state State or province for the shipping address
     * @param postalCode Postal code for the shipping address
     * @param country Country for the shipping address
     * @param shippingMethod Method of shipping selected for the order
     */
    public ShippingInfo(Order order, String recipientName, String addressLine1, 
            String city, String state, String postalCode, String country,
            ShippingMethod shippingMethod) {
        this.order = order;
        this.recipientName = recipientName;
        this.addressLine1 = addressLine1;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.shippingMethod = shippingMethod;
        this.address = addressLine1;
        this.zipCode = postalCode;
    }

    /**
     * Updates the tracking information with a new tracking number and estimated delivery date
     * 
     * @param trackingNumber New tracking number for the shipment
     * @param estimatedDeliveryDate New estimated date of delivery
     */
    public void updateTrackingInfo(String trackingNumber, LocalDate estimatedDeliveryDate) {
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Tracking number cannot be null or empty");
        }
        if (estimatedDeliveryDate == null) {
            throw new IllegalArgumentException("Estimated delivery date cannot be null");
        }
        if (estimatedDeliveryDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Estimated delivery date cannot be in the past");
        }
        
        this.trackingNumber = trackingNumber;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
        
        // TODO: Notify the customer about updated tracking information
    }

    /**
     * Returns the complete formatted address as a string
     * 
     * @return The formatted address string
     */
    public String getFormattedAddress() {
        StringBuilder addressBuilder = new StringBuilder();
        addressBuilder.append(recipientName).append("\n");
        addressBuilder.append(addressLine1).append("\n");
        
        if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
            addressBuilder.append(addressLine2).append("\n");
        }
        
        addressBuilder.append(city).append(", ").append(state).append(" ").append(postalCode).append("\n");
        addressBuilder.append(country);
        
        return addressBuilder.toString();
    }

    /**
     * Get the order associated with this shipping information
     * 
     * @return The associated order
     */
    public Order getOrder() {
        return order;
    }

    /**
     * Set the order associated with this shipping information
     * 
     * @param order The order to associate
     */
    public void setOrder(Order order) {
        this.order = order;
    }

    /**
     * Get the name of the recipient
     * 
     * @return The recipient's name
     */
    public String getRecipientName() {
        return recipientName;
    }

    /**
     * Set the name of the recipient
     * 
     * @param recipientName The recipient's name
     */
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    /**
     * Get the first line of the shipping address
     * 
     * @return The first address line
     */
    public String getAddressLine1() {
        return addressLine1;
    }

    /**
     * Set the first line of the shipping address
     * 
     * @param addressLine1 The first address line
     */
    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
        this.address = addressLine1;
    }

    /**
     * Get the second line of the shipping address
     * 
     * @return The second address line
     */
    public String getAddressLine2() {
        return addressLine2;
    }

    /**
     * Set the second line of the shipping address
     * 
     * @param addressLine2 The second address line
     */
    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    /**
     * Get the city for the shipping address
     * 
     * @return The city
     */
    public String getCity() {
        return city;
    }

    /**
     * Set the city for the shipping address
     * 
     * @param city The city
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Get the state or province for the shipping address
     * 
     * @return The state or province
     */
    public String getState() {
        return state;
    }

    /**
     * Set the state or province for the shipping address
     * 
     * @param state The state or province
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Get the postal code for the shipping address
     * 
     * @return The postal code
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Set the postal code for the shipping address
     * 
     * @param postalCode The postal code
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
        this.zipCode = postalCode;
    }

    /**
     * Get the country for the shipping address
     * 
     * @return The country
     */
    public String getCountry() {
        return country;
    }

    /**
     * Set the country for the shipping address
     * 
     * @param country The country
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Get the contact phone number for shipping
     * 
     * @return The phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Set the contact phone number for shipping
     * 
     * @param phoneNumber The phone number
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Get the method of shipping selected for the order
     * 
     * @return The shipping method
     */
    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    /**
     * Set the method of shipping selected for the order
     * 
     * @param shippingMethod The shipping method
     */
    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
        
        // FIXME: Recalculate estimated delivery date based on new shipping method
    }

    /**
     * Get the tracking number for the shipment
     * 
     * @return The tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }

    /**
     * Set the tracking number for the shipment
     * 
     * @param trackingNumber The tracking number
     */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /**
     * Get the estimated date of delivery
     * 
     * @return The estimated delivery date
     */
    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    /**
     * Set the estimated date of delivery
     * 
     * @param estimatedDeliveryDate The estimated delivery date
     */
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }
    
    /**
     * Get the address (alias for addressLine1)
     * 
     * @return The address
     */
    public String getAddress() {
        return address != null ? address : addressLine1;
    }
    
    /**
     * Set the address (alias for addressLine1)
     * 
     * @param address The address
     */
    public void setAddress(String address) {
        this.address = address;
        this.addressLine1 = address;
    }
    
    /**
     * Get the zip code (alias for postalCode)
     * 
     * @return The zip code
     */
    public String getZipCode() {
        return zipCode != null ? zipCode : postalCode;
    }
    
    /**
     * Set the zip code (alias for postalCode)
     * 
     * @param zipCode The zip code
     */
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
        this.postalCode = zipCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        ShippingInfo that = (ShippingInfo) o;
        
        // Use business key equality - a shipping info is uniquely identified by its order
        return Objects.equals(order, that.order);
    }

    @Override
    public int hashCode() {
        // Use business key for hash code
        return Objects.hash(super.hashCode(), order);
    }

    @Override
    public String toString() {
        return "ShippingInfo{" +
                "recipientName='" + recipientName + '\'' +
                ", addressLine1='" + addressLine1 + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", country='" + country + '\'' +
                ", shippingMethod=" + shippingMethod +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", estimatedDeliveryDate=" + estimatedDeliveryDate +
                '}';
    }
}