package com.gradlemedium200.ordermanagement.dto;

import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import java.io.Serializable;

/**
 * Data Transfer Object for checkout requests.
 * This class encapsulates all the information needed to process a checkout request.
 */
public class CheckoutRequestDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long cartId;
    private ShippingMethod shippingMethod;
    private ShippingInfoDTO shippingInfo;
    private String discountCode;
    private PaymentInfoDTO paymentInfo;
    
    /**
     * Default constructor.
     */
    public CheckoutRequestDTO() {
    }
    
    /**
     * Constructor with required fields.
     *
     * @param cartId the ID of the shopping cart
     * @param shippingMethod the selected shipping method
     * @param shippingInfo the shipping information
     * @param paymentInfo the payment information
     */
    public CheckoutRequestDTO(Long cartId, ShippingMethod shippingMethod, 
                            ShippingInfoDTO shippingInfo, PaymentInfoDTO paymentInfo) {
        this.cartId = cartId;
        this.shippingMethod = shippingMethod;
        this.shippingInfo = shippingInfo;
        this.paymentInfo = paymentInfo;
    }
    
    /**
     * Gets the cart ID.
     *
     * @return the cart ID
     */
    public Long getCartId() {
        return cartId;
    }
    
    /**
     * Sets the cart ID.
     *
     * @param cartId the cart ID to set
     */
    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }
    
    /**
     * Gets the shipping method.
     *
     * @return the shipping method
     */
    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }
    
    /**
     * Sets the shipping method.
     *
     * @param shippingMethod the shipping method to set
     */
    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }
    
    /**
     * Gets the shipping information.
     *
     * @return the shipping information
     */
    public ShippingInfoDTO getShippingInfo() {
        return shippingInfo;
    }
    
    /**
     * Sets the shipping information.
     *
     * @param shippingInfo the shipping information to set
     */
    public void setShippingInfo(ShippingInfoDTO shippingInfo) {
        this.shippingInfo = shippingInfo;
    }
    
    /**
     * Gets the discount code.
     *
     * @return the discount code
     */
    public String getDiscountCode() {
        return discountCode;
    }
    
    /**
     * Sets the discount code.
     *
     * @param discountCode the discount code to set
     */
    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }
    
    /**
     * Gets the payment information.
     *
     * @return the payment information
     */
    public PaymentInfoDTO getPaymentInfo() {
        return paymentInfo;
    }
    
    /**
     * Sets the payment information.
     *
     * @param paymentInfo the payment information to set
     */
    public void setPaymentInfo(PaymentInfoDTO paymentInfo) {
        this.paymentInfo = paymentInfo;
    }
    
    @Override
    public String toString() {
        return "CheckoutRequestDTO{" +
               "cartId=" + cartId +
               ", shippingMethod=" + shippingMethod +
               ", discountCode='" + discountCode + '\'' +
               ", shippingInfo present=" + (shippingInfo != null) +
               ", paymentInfo present=" + (paymentInfo != null) +
               '}';
    }
}