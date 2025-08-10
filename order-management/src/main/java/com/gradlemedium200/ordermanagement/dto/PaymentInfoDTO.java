package com.gradlemedium200.ordermanagement.dto;

import java.io.Serializable;
import java.time.YearMonth;

/**
 * Data Transfer Object for payment information.
 * This class encapsulates payment details required for checkout.
 */
public class PaymentInfoDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String paymentMethod;
    private String cardNumber;
    private String cardholderName;
    private String expirationMonth;
    private String expirationYear;
    private String cvv;
    private String billingAddress;
    private String billingCity;
    private String billingState;
    private String billingZipCode;
    private String billingCountry;
    
    /**
     * Default constructor.
     */
    public PaymentInfoDTO() {
    }
    
    /**
     * Constructor with essential fields for card payment.
     *
     * @param paymentMethod the payment method (e.g., "CREDIT_CARD", "PAYPAL")
     * @param cardNumber the card number
     * @param cardholderName the name of the cardholder
     * @param expirationMonth the expiration month (MM)
     * @param expirationYear the expiration year (YYYY)
     * @param cvv the card verification value
     */
    public PaymentInfoDTO(String paymentMethod, String cardNumber, String cardholderName,
                        String expirationMonth, String expirationYear, String cvv) {
        this.paymentMethod = paymentMethod;
        this.cardNumber = cardNumber;
        this.cardholderName = cardholderName;
        this.expirationMonth = expirationMonth;
        this.expirationYear = expirationYear;
        this.cvv = cvv;
    }
    
    /**
     * Gets the payment method.
     *
     * @return the payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * Sets the payment method.
     *
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Gets the card number.
     *
     * @return the card number
     */
    public String getCardNumber() {
        return cardNumber;
    }
    
    /**
     * Sets the card number.
     *
     * @param cardNumber the card number to set
     */
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    
    /**
     * Gets the cardholder name.
     *
     * @return the cardholder name
     */
    public String getCardholderName() {
        return cardholderName;
    }
    
    /**
     * Sets the cardholder name.
     *
     * @param cardholderName the cardholder name to set
     */
    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }
    
    /**
     * Gets the expiration month.
     *
     * @return the expiration month
     */
    public String getExpirationMonth() {
        return expirationMonth;
    }
    
    /**
     * Sets the expiration month.
     *
     * @param expirationMonth the expiration month to set
     */
    public void setExpirationMonth(String expirationMonth) {
        this.expirationMonth = expirationMonth;
    }
    
    /**
     * Gets the expiration year.
     *
     * @return the expiration year
     */
    public String getExpirationYear() {
        return expirationYear;
    }
    
    /**
     * Sets the expiration year.
     *
     * @param expirationYear the expiration year to set
     */
    public void setExpirationYear(String expirationYear) {
        this.expirationYear = expirationYear;
    }
    
    /**
     * Gets the CVV.
     *
     * @return the CVV
     */
    public String getCvv() {
        return cvv;
    }
    
    /**
     * Sets the CVV.
     *
     * @param cvv the CVV to set
     */
    public void setCvv(String cvv) {
        this.cvv = cvv;
    }
    
    /**
     * Gets the billing address.
     *
     * @return the billing address
     */
    public String getBillingAddress() {
        return billingAddress;
    }
    
    /**
     * Sets the billing address.
     *
     * @param billingAddress the billing address to set
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    /**
     * Gets the billing city.
     *
     * @return the billing city
     */
    public String getBillingCity() {
        return billingCity;
    }
    
    /**
     * Sets the billing city.
     *
     * @param billingCity the billing city to set
     */
    public void setBillingCity(String billingCity) {
        this.billingCity = billingCity;
    }
    
    /**
     * Gets the billing state.
     *
     * @return the billing state
     */
    public String getBillingState() {
        return billingState;
    }
    
    /**
     * Sets the billing state.
     *
     * @param billingState the billing state to set
     */
    public void setBillingState(String billingState) {
        this.billingState = billingState;
    }
    
    /**
     * Gets the billing zip code.
     *
     * @return the billing zip code
     */
    public String getBillingZipCode() {
        return billingZipCode;
    }
    
    /**
     * Sets the billing zip code.
     *
     * @param billingZipCode the billing zip code to set
     */
    public void setBillingZipCode(String billingZipCode) {
        this.billingZipCode = billingZipCode;
    }
    
    /**
     * Gets the billing country.
     *
     * @return the billing country
     */
    public String getBillingCountry() {
        return billingCountry;
    }
    
    /**
     * Sets the billing country.
     *
     * @param billingCountry the billing country to set
     */
    public void setBillingCountry(String billingCountry) {
        this.billingCountry = billingCountry;
    }
    
    /**
     * Validates if the card is expired.
     *
     * @return true if the card is expired, false otherwise
     */
    public boolean isCardExpired() {
        if (expirationMonth == null || expirationYear == null) {
            return true;
        }
        
        try {
            int month = Integer.parseInt(expirationMonth);
            int year = Integer.parseInt(expirationYear);
            
            YearMonth cardExpiration = YearMonth.of(year, month);
            YearMonth currentDate = YearMonth.now();
            
            return cardExpiration.isBefore(currentDate);
        } catch (Exception e) {
            return true;
        }
    }
    
    /**
     * Gets a masked version of the card number for display purposes.
     *
     * @return the masked card number
     */
    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        
        int len = cardNumber.length();
        String lastFour = cardNumber.substring(len - 4);
        return "**** **** **** " + lastFour;
    }
    
    @Override
    public String toString() {
        return "PaymentInfoDTO{" +
               "paymentMethod='" + paymentMethod + '\'' +
               ", cardNumber='" + getMaskedCardNumber() + '\'' +
               ", cardholderName='" + cardholderName + '\'' +
               ", expirationMonth='" + expirationMonth + '\'' +
               ", expirationYear='" + expirationYear + '\'' +
               '}';
    }
}