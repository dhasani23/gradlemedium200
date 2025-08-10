package com.gradlemedium200.ordermanagement.dto;

import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;

import java.math.BigDecimal;
import java.io.Serializable;

/**
 * Data Transfer Object representing a summary of checkout information for an order.
 * This class contains information about costs, shipping method, and discount applied.
 */
public class CheckoutSummaryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long cartId;
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal tax;
    private BigDecimal discount;
    private BigDecimal total;
    private ShippingMethod shippingMethod;
    private String discountCode;

    // Default constructor
    public CheckoutSummaryDTO() {
        this.subtotal = BigDecimal.ZERO;
        this.shippingCost = BigDecimal.ZERO;
        this.tax = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }

    /**
     * Constructor with essential fields.
     *
     * @param cartId         the ID of the shopping cart
     * @param subtotal       the subtotal of all items in the cart
     * @param shippingCost   the cost of shipping
     * @param tax            the tax amount
     * @param discount       the discount amount
     * @param shippingMethod the selected shipping method
     */
    public CheckoutSummaryDTO(Long cartId, BigDecimal subtotal, BigDecimal shippingCost, 
                             BigDecimal tax, BigDecimal discount, ShippingMethod shippingMethod) {
        this.cartId = cartId;
        this.subtotal = subtotal;
        this.shippingCost = shippingCost;
        this.tax = tax;
        this.discount = discount;
        this.shippingMethod = shippingMethod;
        this.total = subtotal.add(shippingCost).add(tax).subtract(discount);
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
     * Gets the subtotal.
     *
     * @return the subtotal
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /**
     * Sets the subtotal.
     *
     * @param subtotal the subtotal to set
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
        recalculateTotal();
    }

    /**
     * Gets the shipping cost.
     *
     * @return the shipping cost
     */
    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    /**
     * Sets the shipping cost.
     *
     * @param shippingCost the shipping cost to set
     */
    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
        recalculateTotal();
    }

    /**
     * Gets the tax amount.
     *
     * @return the tax amount
     */
    public BigDecimal getTax() {
        return tax;
    }

    /**
     * Sets the tax amount.
     *
     * @param tax the tax amount to set
     */
    public void setTax(BigDecimal tax) {
        this.tax = tax;
        recalculateTotal();
    }

    /**
     * Gets the discount amount.
     *
     * @return the discount amount
     */
    public BigDecimal getDiscount() {
        return discount;
    }

    /**
     * Sets the discount amount.
     *
     * @param discount the discount amount to set
     */
    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
        recalculateTotal();
    }

    /**
     * Gets the total amount.
     *
     * @return the total amount
     */
    public BigDecimal getTotal() {
        return total;
    }

    /**
     * Sets the total amount.
     *
     * @param total the total amount to set
     */
    public void setTotal(BigDecimal total) {
        this.total = total;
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
     * Recalculates the total amount based on subtotal, shipping cost, tax, and discount.
     */
    private void recalculateTotal() {
        this.total = BigDecimal.ZERO;
        
        if (subtotal != null) {
            this.total = this.total.add(subtotal);
        }
        
        if (shippingCost != null) {
            this.total = this.total.add(shippingCost);
        }
        
        if (tax != null) {
            this.total = this.total.add(tax);
        }
        
        if (discount != null) {
            this.total = this.total.subtract(discount);
        }
        
        // Ensure total is never negative
        if (this.total.compareTo(BigDecimal.ZERO) < 0) {
            this.total = BigDecimal.ZERO;
        }
    }

    @Override
    public String toString() {
        return "CheckoutSummaryDTO{" +
               "cartId=" + cartId +
               ", subtotal=" + subtotal +
               ", shippingCost=" + shippingCost +
               ", tax=" + tax +
               ", discount=" + discount +
               ", total=" + total +
               ", shippingMethod=" + shippingMethod +
               ", discountCode='" + discountCode + '\'' +
               '}';
    }
}