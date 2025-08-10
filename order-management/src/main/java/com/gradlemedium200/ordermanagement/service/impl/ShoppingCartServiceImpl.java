package com.gradlemedium200.ordermanagement.service.impl;

import com.gradlemedium200.ordermanagement.model.CartItem;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.repository.ShoppingCartRepository;
import com.gradlemedium200.ordermanagement.service.ShoppingCartService;
import com.gradlemedium200.productcatalog.service.ProductService;
import com.gradlemedium200.usermanagement.service.UserService;
import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.usermanagement.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the ShoppingCartService interface that manages shopping cart operations.
 * This service provides functionality for creating and managing shopping carts, adding/removing items,
 * and merging anonymous carts with user carts.
 */
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private static final Logger logger = LoggerFactory.getLogger(ShoppingCartServiceImpl.class);
    
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;
    private final UserService userService;

    /**
     * Constructor for dependency injection.
     *
     * @param shoppingCartRepository Repository for shopping cart operations
     * @param productService Service for product operations
     * @param userService Service for user operations
     */
    @Autowired
    public ShoppingCartServiceImpl(ShoppingCartRepository shoppingCartRepository,
                                  ProductService productService,
                                  UserService userService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
        this.userService = userService;
    }

    /**
     * Creates a new shopping cart for the specified user.
     *
     * @param userId ID of the user who owns the cart
     * @return The newly created shopping cart
     */
    @Override
    @Transactional
    public ShoppingCart createCart(Long userId) {
        logger.debug("Creating new shopping cart for user ID: {}", userId);
        
        // Check if user exists
        User user = userService.findUserById(userId);
        if (user == null) {
            logger.error("Failed to create cart. User not found with ID: {}", userId);
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        // Check if user already has a cart
        Optional<ShoppingCart> existingCart = shoppingCartRepository.findByUser_Id(userId);
        if (existingCart.isPresent()) {
            logger.info("User already has a cart. Returning existing cart instead.");
            return existingCart.get();
        }
        
        // Create new cart
        ShoppingCart cart = new ShoppingCart();
        cart.setUser(user);
        cart.setCartItems(new ArrayList<>());
        cart.setLastUpdated(LocalDateTime.now());
        cart.setTotalItems(0);
        cart.setTotalAmount(BigDecimal.ZERO);
        
        return shoppingCartRepository.save(cart);
    }

    /**
     * Retrieves the shopping cart for a specific user.
     *
     * @param userId ID of the user
     * @return The user's shopping cart, or null if not found
     */
    @Override
    public ShoppingCart getCartByUserId(Long userId) {
        logger.debug("Retrieving shopping cart for user ID: {}", userId);
        return shoppingCartRepository.findByUser_Id(userId).orElse(null);
    }
    
    /**
     * Retrieves the shopping cart by its ID.
     * 
     * @param cartId ID of the cart to retrieve
     * @return The shopping cart
     * @throws IllegalArgumentException if the cart is not found
     */
    @Override
    public ShoppingCart getCartById(Long cartId) {
        logger.debug("Retrieving shopping cart with ID: {}", cartId);
        return shoppingCartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Shopping cart not found with ID: " + cartId));
    }

    /**
     * Adds an item to the shopping cart.
     *
     * @param cartId ID of the cart
     * @param productId ID of the product to add
     * @param quantity Quantity of the product to add
     * @return The newly added cart item
     */
    @Override
    @Transactional
    public CartItem addItemToCart(Long cartId, Long productId, int quantity) {
        logger.debug("Adding product ID: {} to cart ID: {} with quantity: {}", productId, cartId, quantity);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Get the shopping cart
        ShoppingCart cart = shoppingCartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Shopping cart not found with ID: " + cartId));
        
        // Get the product
        Product product = productService.getProductEntityById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }
        
        // Check if product already exists in cart
        Optional<CartItem> existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
        
        CartItem cartItem;
        
        if (existingItem.isPresent()) {
            // Update existing item quantity
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + quantity;
            cartItem.setQuantity(newQuantity);
            cartItem.calculateTotalPrice();
            logger.info("Updated quantity for existing cart item with product ID: {}", productId);
        } else {
            // Create new cart item
            cartItem = new CartItem();
            cartItem.setShoppingCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItem.setAddedDate(LocalDateTime.now());
            cartItem.calculateTotalPrice();
            
            cart.getCartItems().add(cartItem);
            logger.info("Added new product to cart with ID: {}", productId);
        }
        
        // Update cart totals
        cart.calculateTotals();
        cart.setLastUpdated(LocalDateTime.now());
        
        // Save the cart
        shoppingCartRepository.save(cart);
        
        return cartItem;
    }

    /**
     * Updates the quantity of an item in the cart.
     *
     * @param cartItemId ID of the cart item
     * @param quantity New quantity
     * @return The updated cart item
     */
    @Override
    @Transactional
    public CartItem updateCartItemQuantity(Long cartItemId, int quantity) {
        logger.debug("Updating cart item ID: {} with quantity: {}", cartItemId, quantity);
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Find the cart item
        Optional<CartItem> optionalCartItem = shoppingCartRepository.findCartItemById(cartItemId);
        if (!optionalCartItem.isPresent()) {
            throw new IllegalArgumentException("Cart item not found with ID: " + cartItemId);
        }
        
        CartItem cartItem = optionalCartItem.get();
        ShoppingCart cart = cartItem.getShoppingCart();
        
        // Update quantity
        cartItem.setQuantity(quantity);
        cartItem.calculateTotalPrice();
        
        // Update cart totals
        cart.calculateTotals();
        cart.setLastUpdated(LocalDateTime.now());
        
        // Save the cart
        shoppingCartRepository.save(cart);
        
        return cartItem;
    }

    /**
     * Removes an item from the shopping cart.
     *
     * @param cartItemId ID of the cart item to remove
     */
    @Override
    @Transactional
    public void removeItemFromCart(Long cartItemId) {
        logger.debug("Removing cart item with ID: {}", cartItemId);
        
        // Find the cart item
        Optional<CartItem> optionalCartItem = shoppingCartRepository.findCartItemById(cartItemId);
        if (!optionalCartItem.isPresent()) {
            logger.warn("Attempted to remove non-existent cart item with ID: {}", cartItemId);
            return;
        }
        
        CartItem cartItem = optionalCartItem.get();
        ShoppingCart cart = cartItem.getShoppingCart();
        
        // Remove item from cart
        cart.getCartItems().remove(cartItem);
        
        // Update cart totals
        cart.calculateTotals();
        cart.setLastUpdated(LocalDateTime.now());
        
        // Save the cart
        shoppingCartRepository.save(cart);
        
        logger.info("Successfully removed cart item with ID: {}", cartItemId);
    }

    /**
     * Removes all items from the shopping cart.
     *
     * @param cartId ID of the cart to clear
     */
    @Override
    @Transactional
    public void clearCart(Long cartId) {
        logger.debug("Clearing shopping cart with ID: {}", cartId);
        
        // Get the shopping cart
        ShoppingCart cart = shoppingCartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Shopping cart not found with ID: " + cartId));
        
        // Clear items
        cart.getCartItems().clear();
        
        // Update cart totals
        cart.setTotalItems(0);
        cart.setTotalAmount(BigDecimal.ZERO);
        cart.setLastUpdated(LocalDateTime.now());
        
        // Save the cart
        shoppingCartRepository.save(cart);
        
        logger.info("Successfully cleared shopping cart with ID: {}", cartId);
    }

    /**
     * Merges an anonymous cart with a user's cart after login.
     * Items from the anonymous cart are transferred to the user's cart.
     *
     * @param anonymousCartId ID of the anonymous cart
     * @param userId ID of the user
     * @return The merged shopping cart
     */
    @Override
    @Transactional
    public ShoppingCart mergeAnonymousCartWithUserCart(Long anonymousCartId, Long userId) {
        logger.debug("Merging anonymous cart ID: {} with user ID: {}", anonymousCartId, userId);
        
        // Get the anonymous cart
        ShoppingCart anonymousCart = shoppingCartRepository.findById(anonymousCartId)
                .orElseThrow(() -> new IllegalArgumentException("Anonymous cart not found with ID: " + anonymousCartId));
        
        // Get or create the user cart
        ShoppingCart userCart = getOrCreateCart(userId);
        
        // If anonymous cart is empty, just return the user cart
        if (anonymousCart.getCartItems().isEmpty()) {
            logger.info("Anonymous cart is empty. No merge needed.");
            return userCart;
        }
        
        // Merge cart items
        for (CartItem anonymousItem : new ArrayList<>(anonymousCart.getCartItems())) {
            // Check if product already exists in user cart
            Optional<CartItem> existingItem = userCart.getCartItems().stream()
                    .filter(item -> item.getProduct().getId().equals(anonymousItem.getProduct().getId()))
                    .findFirst();
            
            if (existingItem.isPresent()) {
                // Update existing item quantity
                CartItem userItem = existingItem.get();
                int newQuantity = userItem.getQuantity() + anonymousItem.getQuantity();
                userItem.setQuantity(newQuantity);
                userItem.calculateTotalPrice();
            } else {
                // Create new cart item in user cart
                CartItem newUserItem = new CartItem();
                newUserItem.setShoppingCart(userCart);
                newUserItem.setProduct(anonymousItem.getProduct());
                newUserItem.setQuantity(anonymousItem.getQuantity());
                newUserItem.setAddedDate(LocalDateTime.now());
                newUserItem.calculateTotalPrice();
                
                userCart.getCartItems().add(newUserItem);
            }
        }
        
        // Update user cart totals
        userCart.calculateTotals();
        userCart.setLastUpdated(LocalDateTime.now());
        
        // Save user cart
        userCart = shoppingCartRepository.save(userCart);
        
        // Clear and delete the anonymous cart
        anonymousCart.getCartItems().clear();
        shoppingCartRepository.delete(anonymousCart);
        
        logger.info("Successfully merged anonymous cart into user cart");
        return userCart;
    }

    /**
     * Gets the user's cart or creates a new one if it doesn't exist.
     *
     * @param userId ID of the user
     * @return The user's shopping cart
     */
    private ShoppingCart getOrCreateCart(Long userId) {
        logger.debug("Getting or creating cart for user ID: {}", userId);
        
        ShoppingCart cart = getCartByUserId(userId);
        
        if (cart == null) {
            logger.info("Cart not found for user. Creating new cart.");
            cart = createCart(userId);
        }
        
        return cart;
    }
    
    /**
     * Calculates the total price for a shopping cart.
     * 
     * @param cartId ID of the shopping cart
     * @return The total price of all items in the cart
     */
    @Override
    public BigDecimal calculateCartTotal(Long cartId) {
        logger.debug("Calculating total for cart ID: {}", cartId);
        
        ShoppingCart cart = getCartById(cartId);
        
        // Calculate total from cart items
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.getCartItems()) {
            total = total.add(item.getTotalPrice());
        }
        
        return total;
    }
}