package com.gradlemedium200.core.validation;

import com.gradlemedium200.core.exception.ValidationException;
import com.gradlemedium200.core.model.Order;
import com.gradlemedium200.core.model.Order.OrderItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Validator implementation for order validation.
 * This class provides methods to validate Order objects and their properties.
 */
@Component
public class OrderValidator implements Validator {

    private static final int MIN_ADDRESS_LENGTH = 10;
    private static final int MAX_ADDRESS_LENGTH = 255;

    /**
     * Validates an order object and throws a ValidationException if validation fails.
     *
     * @param object the order object to validate
     * @throws ValidationException if validation fails
     * @throws ClassCastException if the object is not an Order
     */
    @Override
    public void validate(Object object) throws ValidationException {
        if (object == null) {
            throw new ValidationException("Order cannot be null");
        }

        if (!(object instanceof Order)) {
            throw new ValidationException("Object is not an Order");
        }

        Order order = (Order) object;
        Map<String, String> violations = new HashMap<>();

        // Validate order number
        if (order.getOrderNumber() == null || order.getOrderNumber().trim().isEmpty()) {
            violations.put("orderNumber", "Order number cannot be empty");
        }

        // Validate user
        if (order.getUser() == null) {
            violations.put("user", "User cannot be null");
        }

        // Validate total amount
        if (order.getTotalAmount() == null) {
            violations.put("totalAmount", "Total amount cannot be null");
        } else if (order.getTotalAmount().compareTo(BigDecimal.ZERO) < 0) {
            violations.put("totalAmount", "Total amount cannot be negative");
        }

        // Validate order date
        if (order.getOrderDate() == null) {
            violations.put("orderDate", "Order date cannot be null");
        }

        // Validate status
        if (order.getStatus() == null || order.getStatus().trim().isEmpty()) {
            violations.put("status", "Status cannot be empty");
        }

        // Validate addresses
        try {
            validateAddress(order.getShippingAddress(), "shippingAddress");
        } catch (ValidationException e) {
            violations.put("shippingAddress", e.getMessage());
        }

        try {
            validateAddress(order.getBillingAddress(), "billingAddress");
        } catch (ValidationException e) {
            violations.put("billingAddress", e.getMessage());
        }

        // Validate items
        try {
            validateItems(order.getItems());
        } catch (ValidationException e) {
            violations.putAll(e.getViolations());
        }

        if (!violations.isEmpty()) {
            throw new ValidationException("Order validation failed", violations);
        }
    }

    /**
     * Checks if an order is valid without throwing an exception.
     *
     * @param object the order object to check
     * @return true if the order is valid, false otherwise
     */
    @Override
    public boolean isValid(Object object) {
        try {
            validate(object);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }

    /**
     * Validates order items and throws a ValidationException if validation fails.
     *
     * @param items the list of order items to validate
     * @throws ValidationException if validation fails
     */
    public void validateItems(List<OrderItem> items) throws ValidationException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Order must have at least one item");
        }

        Map<String, String> violations = new HashMap<>();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            String prefix = "items[" + i + "].";

            if (item == null) {
                violations.put(prefix + "item", "Order item cannot be null");
                continue;
            }

            // Validate product
            if (item.getProduct() == null) {
                violations.put(prefix + "product", "Product cannot be null");
            }

            // Validate quantity
            if (item.getQuantity() <= 0) {
                violations.put(prefix + "quantity", "Quantity must be greater than zero");
            }

            // Validate price
            if (item.getPrice() == null) {
                violations.put(prefix + "price", "Price cannot be null");
            } else if (item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                violations.put(prefix + "price", "Price cannot be negative");
            }
        }

        if (!violations.isEmpty()) {
            throw new ValidationException("Order items validation failed", violations);
        }
    }

    /**
     * Validates an address and throws a ValidationException if validation fails.
     *
     * @param address the address to validate
     * @param fieldName the name of the address field
     * @throws ValidationException if validation fails
     */
    public void validateAddress(String address, String fieldName) throws ValidationException {
        if (address == null || address.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty");
        }

        String trimmedAddress = address.trim();
        if (trimmedAddress.length() < MIN_ADDRESS_LENGTH) {
            throw new ValidationException(fieldName + " must be at least " + MIN_ADDRESS_LENGTH + " characters long");
        }

        if (trimmedAddress.length() > MAX_ADDRESS_LENGTH) {
            throw new ValidationException(fieldName + " cannot exceed " + MAX_ADDRESS_LENGTH + " characters");
        }

        // TODO: Add more sophisticated address validation rules if needed
        // FIXME: Consider using a third-party address validation service for production use
    }
}