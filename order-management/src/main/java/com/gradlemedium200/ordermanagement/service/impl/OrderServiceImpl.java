package com.gradlemedium200.ordermanagement.service.impl;

import com.gradlemedium200.ordermanagement.exception.OrderNotFoundException;
import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.model.OrderItem;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.model.CartItem;
import com.gradlemedium200.ordermanagement.model.enums.OrderStatus;
import com.gradlemedium200.ordermanagement.model.enums.ShippingMethod;
import com.gradlemedium200.ordermanagement.repository.OrderRepository;
import com.gradlemedium200.ordermanagement.repository.OrderItemRepository;
import com.gradlemedium200.ordermanagement.service.OrderService;
import com.gradlemedium200.productcatalog.service.ProductService;
import com.gradlemedium200.usermanagement.service.UserService;
import com.gradlemedium200.usermanagement.model.User;
import com.gradlemedium200.productcatalog.model.Product;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of the OrderService interface that handles order processing operations.
 * This service manages the creation, retrieval, and modification of orders in the system.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductService productService;
    private final UserService userService;
    
    /**
     * Constructor for dependency injection.
     * 
     * @param orderRepository Repository for order operations
     * @param orderItemRepository Repository for order item operations
     * @param productService Service for product operations
     * @param userService Service for user operations
     */
    @Autowired
    public OrderServiceImpl(
            OrderRepository orderRepository, 
            OrderItemRepository orderItemRepository,
            ProductService productService,
            UserService userService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productService = productService;
        this.userService = userService;
    }
    
    /**
     * Creates a new order for the user based on their shopping cart.
     * 
     * @param userId User ID of the customer
     * @param shoppingCartId ID of the shopping cart to convert to an order
     * @return The newly created Order
     */
    @Override
    @Transactional
    public Order createOrder(Long userId, Long shoppingCartId) {
        logger.info("Creating order for user: {} from shopping cart: {}", userId, shoppingCartId);
        
        // Validate user exists
        User user = userService.getUserById(userId);
        if (user == null) {
            logger.error("User not found with ID: {}", userId);
            throw new IllegalArgumentException("User not found");
        }
        
        // Get user's shopping cart
        // FIXME: Need to inject ShoppingCartService to fetch the cart
        ShoppingCart cart = null; // shoppingCartService.getCartById(shoppingCartId);
        if (cart == null || cart.getCartItems().isEmpty()) {
            logger.error("Shopping cart is empty or not found: {}", shoppingCartId);
            throw new IllegalArgumentException("Shopping cart is empty or not found");
        }
        
        // Create a new order
        Order order = new Order();
        order.setOrderId(generateOrderId());
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.CREATED);
        
        // Save the order first to get an ID
        order = orderRepository.save(order);
        
        // Convert cart items to order items
        // TODO: Handle out-of-stock products
        for (CartItem cartItem : cart.getCartItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPricePerUnit(cartItem.getProduct().getPrice());
            orderItem.setTotalPrice(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            
            orderItemRepository.save(orderItem);
            order.addOrderItem(orderItem);
        }
        
        // Calculate totals
        BigDecimal total = calculateOrderTotal(order.getOrderId());
        order.setSubtotal(total);
        order.setTotalAmount(total); // Will be updated once tax/shipping is calculated
        
        // TODO: Calculate tax and shipping costs
        // TODO: Apply any available discounts
        
        // Update order status to payment pending
        order.setOrderStatus(OrderStatus.PAYMENT_PENDING);
        
        // TODO: Clear the shopping cart once order is created
        // shoppingCartService.clearCart(shoppingCartId);
        
        logger.info("Order created successfully: {}", order.getOrderId());
        return orderRepository.save(order);
    }
    
    /**
     * Creates an order from a shopping cart with additional information.
     * 
     * @param cart The shopping cart to convert to an order
     * @param userId The ID of the user placing the order
     * @param shippingMethod The shipping method to use for the order
     * @param costs Map of cost components (e.g., subtotal, shipping, tax)
     * @return The newly created Order
     */
    @Override
    @Transactional
    public Order createOrderFromCart(ShoppingCart cart, Long userId, ShippingMethod shippingMethod, Map<String, BigDecimal> costs) {
        logger.info("Creating order for user: {} with shipping method: {}", userId, shippingMethod);
        
        // Validate user exists
        User user = userService.getUserById(userId);
        if (user == null) {
            logger.error("User not found with ID: {}", userId);
            throw new IllegalArgumentException("User not found");
        }
        
        // Validate shopping cart
        if (cart == null || cart.getCartItems().isEmpty()) {
            logger.error("Shopping cart is empty or not found");
            throw new IllegalArgumentException("Shopping cart is empty or not found");
        }
        
        // Create a new order
        Order order = new Order();
        order.setOrderId(generateOrderId());
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.CREATED);
        
        // Set financial details
        if (costs != null) {
            order.setSubtotal(costs.getOrDefault("subtotal", BigDecimal.ZERO));
            order.setTax(costs.getOrDefault("tax", BigDecimal.ZERO));
            order.setShippingCost(costs.getOrDefault("shipping", BigDecimal.ZERO));
            order.setDiscount(costs.getOrDefault("discount", BigDecimal.ZERO));
            
            // Calculate total amount
            BigDecimal total = order.getSubtotal()
                    .add(order.getTax())
                    .add(order.getShippingCost())
                    .subtract(order.getDiscount());
            order.setTotalAmount(total);
        }
        
        // Save the order to get an ID
        order = orderRepository.save(order);
        
        // Convert cart items to order items
        for (CartItem cartItem : cart.getCartItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPricePerUnit(cartItem.getProduct().getPrice());
            orderItem.setTotalPrice(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            
            orderItemRepository.save(orderItem);
            order.addOrderItem(orderItem);
        }
        
        // Update order status to payment pending
        order.setOrderStatus(OrderStatus.PAYMENT_PENDING);
        
        logger.info("Order created successfully: {}", order.getOrderId());
        return orderRepository.save(order);
    }
    
    /**
     * Retrieves an order by its ID.
     * 
     * @param orderId The unique identifier of the order
     * @return The Order if found
     * @throws OrderNotFoundException if order is not found
     */
    @Override
    public Order getOrderById(String orderId) {
        logger.debug("Fetching order with ID: {}", orderId);
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
    
    /**
     * Retrieves an order by its ID (Long version).
     * 
     * @param orderId The unique identifier of the order
     * @return The Order if found
     * @throws OrderNotFoundException if order is not found
     */
    @Override
    public Order getOrderById(Long orderId) {
        logger.debug("Fetching order with ID: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId.toString()));
    }
    
    /**
     * Retrieves all orders for a specific user.
     * 
     * @param userId The ID of the user
     * @return List of orders belonging to the user
     */
    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        logger.debug("Fetching all orders for user ID: {}", userId);
        return orderRepository.findByUserId(userId);
    }
    
    /**
     * Updates the status of an order.
     * 
     * @param orderId The ID of the order to update
     * @param status The new status to set
     * @return The updated Order
     * @throws OrderNotFoundException if order is not found
     */
    @Override
    @Transactional
    public Order updateOrderStatus(String orderId, OrderStatus status) {
        logger.info("Updating order status: {} -> {}", orderId, status);
        
        Order order = getOrderById(orderId);
        
        // Validate status transition
        if (!isValidStatusTransition(order.getOrderStatus(), status)) {
            logger.warn("Invalid order status transition from {} to {}", order.getOrderStatus(), status);
            throw new IllegalStateException("Invalid order status transition");
        }
        
        order.setOrderStatus(status);
        return orderRepository.save(order);
    }
    
    /**
     * Cancels an order if it hasn't been shipped yet.
     * 
     * @param orderId The ID of the order to cancel
     * @return The updated Order with CANCELLED status
     * @throws OrderNotFoundException if order is not found
     * @throws IllegalStateException if the order cannot be cancelled
     */
    @Override
    @Transactional
    public Order cancelOrder(String orderId) {
        logger.info("Cancelling order: {}", orderId);
        
        Order order = getOrderById(orderId);
        
        // Check if the order can be cancelled
        if (order.getOrderStatus() == OrderStatus.SHIPPED || 
            order.getOrderStatus() == OrderStatus.DELIVERED ||
            order.getOrderStatus() == OrderStatus.CANCELLED) {
            logger.error("Cannot cancel order {} in status {}", orderId, order.getOrderStatus());
            throw new IllegalStateException("Cannot cancel order in status: " + order.getOrderStatus());
        }
        
        order.setOrderStatus(OrderStatus.CANCELLED);
        
        // TODO: Return products to inventory
        
        return orderRepository.save(order);
    }
    
    /**
     * Adds a new item to an existing order.
     * 
     * @param orderId The ID of the order
     * @param productId The ID of the product to add
     * @param quantity The quantity to add
     * @return The newly created OrderItem
     * @throws OrderNotFoundException if order is not found
     */
    @Override
    @Transactional
    public OrderItem addItemToOrder(String orderId, Long productId, int quantity) {
        logger.info("Adding {} item(s) of product {} to order {}", quantity, productId, orderId);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        Order order = getOrderById(orderId);
        
        // Check if order can be modified
        if (order.getOrderStatus() != OrderStatus.CREATED && 
            order.getOrderStatus() != OrderStatus.PAYMENT_PENDING) {
            logger.error("Cannot add items to order {} in status {}", orderId, order.getOrderStatus());
            throw new IllegalStateException("Cannot modify order in status: " + order.getOrderStatus());
        }
        
        // Get product details
        Product product = productService.getProductEntityById(productId);
        if (product == null) {
            logger.error("Product not found with ID: {}", productId);
            throw new IllegalArgumentException("Product not found");
        }
        
        // Check if item already exists in order
        for (OrderItem item : order.getOrderItems()) {
            if (item.getProduct().getId().equals(productId)) {
                // Update quantity instead of adding new item
                int newQuantity = item.getQuantity() + quantity;
                item.setQuantity(newQuantity);
                item.setTotalPrice(item.getPricePerUnit().multiply(BigDecimal.valueOf(newQuantity)));
                orderItemRepository.save(item);
                
                // Recalculate order total
                order.setSubtotal(calculateOrderTotal(orderId));
                order.setTotalAmount(order.getSubtotal()); // Update with tax/shipping later
                orderRepository.save(order);
                
                return item;
            }
        }
        
        // Create new order item
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(quantity);
        orderItem.setPricePerUnit(product.getPrice());
        orderItem.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        
        orderItem = orderItemRepository.save(orderItem);
        
        // Update order
        order.getOrderItems().add(orderItem);
        order.setSubtotal(calculateOrderTotal(orderId));
        order.setTotalAmount(order.getSubtotal()); // Update with tax/shipping later
        orderRepository.save(order);
        
        return orderItem;
    }
    
    /**
     * Removes an item from an existing order.
     * 
     * @param orderId The ID of the order
     * @param orderItemId The ID of the order item to remove
     * @throws OrderNotFoundException if order is not found
     */
    @Override
    @Transactional
    public void removeItemFromOrder(String orderId, Long orderItemId) {
        logger.info("Removing order item {} from order {}", orderItemId, orderId);
        
        Order order = getOrderById(orderId);
        
        // Check if order can be modified
        if (order.getOrderStatus() != OrderStatus.CREATED && 
            order.getOrderStatus() != OrderStatus.PAYMENT_PENDING) {
            logger.error("Cannot remove items from order {} in status {}", orderId, order.getOrderStatus());
            throw new IllegalStateException("Cannot modify order in status: " + order.getOrderStatus());
        }
        
        // Find and remove the item
        OrderItem itemToRemove = order.getOrderItems().stream()
                .filter(item -> item.getId().equals(orderItemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Order item not found in this order"));
        
        orderItemRepository.delete(itemToRemove);
        order.getOrderItems().remove(itemToRemove);
        
        // Update order totals
        if (order.getOrderItems().isEmpty()) {
            // If no items left, perhaps cancel the order
            order.setSubtotal(BigDecimal.ZERO);
            order.setTotalAmount(BigDecimal.ZERO);
        } else {
            order.setSubtotal(calculateOrderTotal(orderId));
            order.setTotalAmount(order.getSubtotal()); // Update with tax/shipping later
        }
        
        orderRepository.save(order);
    }
    
    /**
     * Calculates the total amount for an order.
     * 
     * @param orderId The ID of the order
     * @return The calculated total amount
     * @throws OrderNotFoundException if order is not found
     */
    @Override
    public BigDecimal calculateOrderTotal(String orderId) {
        logger.debug("Calculating total for order: {}", orderId);
        
        Order order = getOrderById(orderId);
        
        return order.getOrderItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Generates a unique order ID.
     * 
     * @return A unique order ID string
     */
    private String generateOrderId() {
        // Generate a UUID-based order ID with a prefix
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Validates if a status transition is valid.
     * 
     * @param currentStatus The current order status
     * @param newStatus The new order status
     * @return true if the transition is valid, false otherwise
     */
    private boolean isValidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Implement the order status transition rules
        switch (currentStatus) {
            case CREATED:
                // From CREATED, can only go to PAYMENT_PENDING or CANCELLED
                return newStatus == OrderStatus.PAYMENT_PENDING || newStatus == OrderStatus.CANCELLED;
                
            case PAYMENT_PENDING:
                // From PAYMENT_PENDING, can go to PAYMENT_CONFIRMED or CANCELLED
                return newStatus == OrderStatus.PAYMENT_CONFIRMED || newStatus == OrderStatus.CANCELLED;
                
            case PAYMENT_CONFIRMED:
                // From PAYMENT_CONFIRMED, can go to PROCESSING or CANCELLED
                return newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;
                
            case PROCESSING:
                // From PROCESSING, can go to PACKED or CANCELLED
                return newStatus == OrderStatus.PACKED || newStatus == OrderStatus.CANCELLED;
                
            case PACKED:
                // From PACKED, can go to SHIPPED or CANCELLED
                return newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
                
            case SHIPPED:
                // From SHIPPED, can only go to DELIVERED
                return newStatus == OrderStatus.DELIVERED;
                
            case DELIVERED:
                // From DELIVERED, can go to RETURNED or stay as is
                return newStatus == OrderStatus.RETURNED || newStatus == currentStatus;
                
            case RETURNED:
                // From RETURNED, can go to REFUNDED
                return newStatus == OrderStatus.REFUNDED;
                
            case CANCELLED:
            case REFUNDED:
                // Terminal states, cannot transition to any other state
                return newStatus == currentStatus;
                
            default:
                return false;
        }
    }
}