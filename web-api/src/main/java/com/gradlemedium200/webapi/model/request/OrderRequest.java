package com.gradlemedium200.webapi.model.request;

import java.util.List;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Request DTO for order creation or update operations
 */
public class OrderRequest {
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotEmpty(message = "Order items cannot be empty")
    private List<OrderItemRequest> items;
    
    @NotNull(message = "Shipping information is required")
    private ShippingInfoRequest shippingInfo;
    
    private String discountCode;
    
    @NotNull(message = "Payment method ID is required")
    private String paymentMethodId;

    /**
     * Default constructor
     */
    public OrderRequest() {
    }

    /**
     * Full constructor
     * 
     * @param userId User ID placing the order
     * @param items List of items in the order
     * @param shippingInfo Shipping information
     * @param discountCode Optional discount code
     * @param paymentMethodId Payment method ID
     */
    public OrderRequest(Long userId, List<OrderItemRequest> items, 
            ShippingInfoRequest shippingInfo, String discountCode, String paymentMethodId) {
        this.userId = userId;
        this.items = items;
        this.shippingInfo = shippingInfo;
        this.discountCode = discountCode;
        this.paymentMethodId = paymentMethodId;
    }

    // Getters and setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    public ShippingInfoRequest getShippingInfo() {
        return shippingInfo;
    }

    public void setShippingInfo(ShippingInfoRequest shippingInfo) {
        this.shippingInfo = shippingInfo;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }

    public String getPaymentMethodId() {
        return paymentMethodId;
    }

    public void setPaymentMethodId(String paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    /**
     * Request DTO for order items
     */
    public static class OrderItemRequest {
        
        @NotNull(message = "Product ID is required")
        private Long productId;
        
        @NotNull(message = "Quantity is required")
        private Integer quantity;
        
        public OrderItemRequest() {
        }
        
        public OrderItemRequest(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
        
        public Long getProductId() {
            return productId;
        }
        
        public void setProductId(Long productId) {
            this.productId = productId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
    
    /**
     * Request DTO for shipping information
     */
    public static class ShippingInfoRequest {
        
        @NotEmpty(message = "Recipient name is required")
        @Size(max = 100, message = "Recipient name cannot exceed 100 characters")
        private String recipientName;
        
        @NotEmpty(message = "Address line 1 is required")
        @Size(max = 100, message = "Address line 1 cannot exceed 100 characters")
        private String addressLine1;
        
        @Size(max = 100, message = "Address line 2 cannot exceed 100 characters")
        private String addressLine2;
        
        @NotEmpty(message = "City is required")
        @Size(max = 50, message = "City cannot exceed 50 characters")
        private String city;
        
        @NotEmpty(message = "State is required")
        @Size(max = 50, message = "State cannot exceed 50 characters")
        private String state;
        
        @NotEmpty(message = "Postal code is required")
        @Size(max = 20, message = "Postal code cannot exceed 20 characters")
        private String postalCode;
        
        @NotEmpty(message = "Country is required")
        @Size(max = 50, message = "Country cannot exceed 50 characters")
        private String country;
        
        @Size(max = 20, message = "Phone number cannot exceed 20 characters")
        private String phoneNumber;
        
        @NotNull(message = "Shipping method is required")
        private String shippingMethod;
        
        public ShippingInfoRequest() {
        }
        
        public String getRecipientName() {
            return recipientName;
        }
        
        public void setRecipientName(String recipientName) {
            this.recipientName = recipientName;
        }
        
        public String getAddressLine1() {
            return addressLine1;
        }
        
        public void setAddressLine1(String addressLine1) {
            this.addressLine1 = addressLine1;
        }
        
        public String getAddressLine2() {
            return addressLine2;
        }
        
        public void setAddressLine2(String addressLine2) {
            this.addressLine2 = addressLine2;
        }
        
        public String getCity() {
            return city;
        }
        
        public void setCity(String city) {
            this.city = city;
        }
        
        public String getState() {
            return state;
        }
        
        public void setState(String state) {
            this.state = state;
        }
        
        public String getPostalCode() {
            return postalCode;
        }
        
        public void setPostalCode(String postalCode) {
            this.postalCode = postalCode;
        }
        
        public String getCountry() {
            return country;
        }
        
        public void setCountry(String country) {
            this.country = country;
        }
        
        public String getPhoneNumber() {
            return phoneNumber;
        }
        
        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }
        
        public String getShippingMethod() {
            return shippingMethod;
        }
        
        public void setShippingMethod(String shippingMethod) {
            this.shippingMethod = shippingMethod;
        }
    }
}