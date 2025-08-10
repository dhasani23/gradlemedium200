package com.gradlemedium200.ordermanagement.dto;

import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import java.time.LocalDate;
import java.io.Serializable;
import java.util.Objects;

/**
 * Data Transfer Object representing shipping information for API responses and requests.
 * This class encapsulates all shipping details needed for order processing and tracking.
 */
public class ShippingInfoDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String recipientName;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String phoneNumber;
    private ShippingMethod shippingMethod;
    private String trackingNumber;
    private LocalDate estimatedDeliveryDate;
    private String address;
    private String zipCode;
    
    /**
     * Default constructor.
     */
    public ShippingInfoDTO() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Constructs a new ShippingInfoDTO with required fields.
     *
     * @param recipientName    name of the recipient
     * @param addressLine1     first line of the shipping address
     * @param city             city for the shipping address
     * @param state            state or province for the shipping address
     * @param postalCode       postal code for the shipping address
     * @param country          country for the shipping address
     * @param shippingMethod   method of shipping selected for the order
     */
    public ShippingInfoDTO(String recipientName, String addressLine1, String city, 
            String state, String postalCode, String country, ShippingMethod shippingMethod) {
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
     * Fully parameterized constructor.
     *
     * @param id                   ID of the shipping information
     * @param recipientName        name of the recipient
     * @param addressLine1         first line of the shipping address
     * @param addressLine2         second line of the shipping address (optional)
     * @param city                 city for the shipping address
     * @param state                state or province for the shipping address
     * @param postalCode           postal code for the shipping address
     * @param country              country for the shipping address
     * @param phoneNumber          contact phone number for shipping
     * @param shippingMethod       method of shipping selected for the order
     * @param trackingNumber       tracking number for the shipment
     * @param estimatedDeliveryDate estimated date of delivery
     */
    public ShippingInfoDTO(Long id, String recipientName, String addressLine1, String addressLine2,
            String city, String state, String postalCode, String country, String phoneNumber,
            ShippingMethod shippingMethod, String trackingNumber, LocalDate estimatedDeliveryDate) {
        this.id = id;
        this.recipientName = recipientName;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.phoneNumber = phoneNumber;
        this.shippingMethod = shippingMethod;
        this.trackingNumber = trackingNumber;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
        this.address = addressLine1;
        this.zipCode = postalCode;
    }
    
    /**
     * Returns the ID of the shipping information.
     *
     * @return the shipping information ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the ID of the shipping information.
     *
     * @param id the shipping information ID to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setId(Long id) {
        this.id = id;
        return this;
    }
    
    /**
     * Returns the name of the recipient.
     *
     * @return the recipient name
     */
    public String getRecipientName() {
        return recipientName;
    }
    
    /**
     * Sets the name of the recipient.
     *
     * @param recipientName the recipient name to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setRecipientName(String recipientName) {
        this.recipientName = recipientName;
        return this;
    }
    
    /**
     * Returns the first line of the shipping address.
     *
     * @return the first line of the address
     */
    public String getAddressLine1() {
        return addressLine1;
    }
    
    /**
     * Sets the first line of the shipping address.
     *
     * @param addressLine1 the first line of the address to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
        return this;
    }
    
    /**
     * Returns the second line of the shipping address.
     *
     * @return the second line of the address
     */
    public String getAddressLine2() {
        return addressLine2;
    }
    
    /**
     * Sets the second line of the shipping address.
     *
     * @param addressLine2 the second line of the address to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
        return this;
    }
    
    /**
     * Returns the city for the shipping address.
     *
     * @return the city
     */
    public String getCity() {
        return city;
    }
    
    /**
     * Sets the city for the shipping address.
     *
     * @param city the city to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setCity(String city) {
        this.city = city;
        return this;
    }
    
    /**
     * Returns the state or province for the shipping address.
     *
     * @return the state
     */
    public String getState() {
        return state;
    }
    
    /**
     * Sets the state or province for the shipping address.
     *
     * @param state the state to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setState(String state) {
        this.state = state;
        return this;
    }
    
    /**
     * Returns the postal code for the shipping address.
     *
     * @return the postal code
     */
    public String getPostalCode() {
        return postalCode;
    }
    
    /**
     * Sets the postal code for the shipping address.
     *
     * @param postalCode the postal code to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setPostalCode(String postalCode) {
        this.postalCode = postalCode;
        this.zipCode = postalCode;
        return this;
    }
    
    /**
     * Returns the country for the shipping address.
     *
     * @return the country
     */
    public String getCountry() {
        return country;
    }
    
    /**
     * Sets the country for the shipping address.
     *
     * @param country the country to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setCountry(String country) {
        this.country = country;
        return this;
    }
    
    /**
     * Returns the contact phone number for shipping.
     *
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    /**
     * Sets the contact phone number for shipping.
     *
     * @param phoneNumber the phone number to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }
    
    /**
     * Returns the method of shipping selected for the order.
     *
     * @return the shipping method
     */
    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }
    
    /**
     * Sets the method of shipping selected for the order.
     *
     * @param shippingMethod the shipping method to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
        return this;
    }
    
    /**
     * Returns the tracking number for the shipment.
     *
     * @return the tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    /**
     * Sets the tracking number for the shipment.
     *
     * @param trackingNumber the tracking number to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
        return this;
    }
    
    /**
     * Returns the estimated date of delivery.
     *
     * @return the estimated delivery date
     */
    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }
    
    /**
     * Sets the estimated date of delivery.
     *
     * @param estimatedDeliveryDate the estimated delivery date to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
        return this;
    }
    
    /**
     * Returns the address (alias for addressLine1).
     *
     * @return the address
     */
    public String getAddress() {
        return address != null ? address : addressLine1;
    }
    
    /**
     * Sets the address (alias for addressLine1).
     *
     * @param address the address to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setAddress(String address) {
        this.address = address;
        this.addressLine1 = address;
        return this;
    }
    
    /**
     * Returns the zip code (alias for postalCode).
     *
     * @return the zip code
     */
    public String getZipCode() {
        return zipCode != null ? zipCode : postalCode;
    }
    
    /**
     * Sets the zip code (alias for postalCode).
     *
     * @param zipCode the zip code to set
     * @return this ShippingInfoDTO instance
     */
    public ShippingInfoDTO setZipCode(String zipCode) {
        this.zipCode = zipCode;
        this.postalCode = zipCode;
        return this;
    }
    
    /**
     * Returns a formatted string representation of the full address.
     *
     * @return the formatted address
     */
    public String getFormattedAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(recipientName).append("\n");
        sb.append(addressLine1).append("\n");
        
        if (addressLine2 != null && !addressLine2.isEmpty()) {
            sb.append(addressLine2).append("\n");
        }
        
        sb.append(city).append(", ").append(state).append(" ").append(postalCode).append("\n");
        sb.append(country);
        
        return sb.toString();
    }
    
    /**
     * Calculates the delivery date based on the shipping method and current date.
     * 
     * @return the calculated delivery date
     */
    public LocalDate calculateDeliveryDate() {
        // If we already have an estimated date, return it
        if (estimatedDeliveryDate != null) {
            return estimatedDeliveryDate;
        }
        
        // Otherwise calculate based on shipping method
        LocalDate today = LocalDate.now();
        
        if (shippingMethod != null) {
            return today.plusDays(shippingMethod.getEstimatedDays());
        }
        
        // FIXME: This is a default fallback, but should be handled better
        return today.plusDays(7);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ShippingInfoDTO that = (ShippingInfoDTO) o;
        
        return Objects.equals(id, that.id) &&
               Objects.equals(recipientName, that.recipientName) &&
               Objects.equals(addressLine1, that.addressLine1) &&
               Objects.equals(addressLine2, that.addressLine2) &&
               Objects.equals(city, that.city) &&
               Objects.equals(state, that.state) &&
               Objects.equals(postalCode, that.postalCode) &&
               Objects.equals(country, that.country) &&
               Objects.equals(phoneNumber, that.phoneNumber) &&
               shippingMethod == that.shippingMethod &&
               Objects.equals(trackingNumber, that.trackingNumber) &&
               Objects.equals(estimatedDeliveryDate, that.estimatedDeliveryDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, recipientName, addressLine1, addressLine2, city, state,
                postalCode, country, phoneNumber, shippingMethod, trackingNumber, 
                estimatedDeliveryDate);
    }
    
    @Override
    public String toString() {
        return "ShippingInfoDTO{" +
                "id=" + id +
                ", recipientName='" + recipientName + '\'' +
                ", addressLine1='" + addressLine1 + '\'' +
                ", addressLine2='" + addressLine2 + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", postalCode='" + postalCode + '\'' +
                ", country='" + country + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", shippingMethod=" + shippingMethod +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", estimatedDeliveryDate=" + estimatedDeliveryDate +
                '}';
    }
    
    // TODO: Add validation methods for fields like postal code and phone number formats
    // TODO: Consider adding country-specific address format validation
}