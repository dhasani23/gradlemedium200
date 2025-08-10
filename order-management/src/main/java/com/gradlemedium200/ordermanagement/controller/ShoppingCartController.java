package com.gradlemedium200.ordermanagement.controller;

import com.gradlemedium200.ordermanagement.dto.CartItemDTO;
import com.gradlemedium200.ordermanagement.dto.ShoppingCartDTO;
import com.gradlemedium200.ordermanagement.mapper.CartItemMapper;
import com.gradlemedium200.ordermanagement.mapper.ShoppingCartMapper;
import com.gradlemedium200.ordermanagement.model.CartItem;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.service.ShoppingCartService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * REST controller that handles shopping cart API endpoints.
 * 
 * This controller provides endpoints for:
 * - Getting the user's shopping cart
 * - Adding items to the cart
 * - Updating item quantities
 * - Removing items from the cart
 * - Clearing the entire cart
 */
@RestController
@RequestMapping("/api/carts")
public class ShoppingCartController {

    private static final Logger LOGGER = Logger.getLogger(ShoppingCartController.class.getName());
    
    private final ShoppingCartService shoppingCartService;
    private final ShoppingCartMapper shoppingCartMapper;
    private final CartItemMapper cartItemMapper;

    /**
     * Constructor for dependency injection
     *
     * @param shoppingCartService Service for shopping cart operations
     * @param shoppingCartMapper Mapper for converting between ShoppingCart entities and DTOs
     * @param cartItemMapper Mapper for converting between CartItem entities and DTOs
     */
    @Autowired
    public ShoppingCartController(ShoppingCartService shoppingCartService,
                                 ShoppingCartMapper shoppingCartMapper,
                                 CartItemMapper cartItemMapper) {
        this.shoppingCartService = shoppingCartService;
        this.shoppingCartMapper = shoppingCartMapper;
        this.cartItemMapper = cartItemMapper;
    }

    /**
     * REST endpoint to get user's shopping cart
     *
     * @param userId ID of the user whose cart to retrieve
     * @return ResponseEntity containing the ShoppingCartDTO if found, or appropriate error response
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ShoppingCartDTO> getCart(@PathVariable Long userId) {
        LOGGER.log(Level.INFO, "Request to get cart for user: {0}", userId);
        
        try {
            ShoppingCart cart = shoppingCartService.getCartByUserId(userId);
            
            if (cart == null) {
                // If no cart exists, create a new empty cart
                cart = shoppingCartService.createCart(userId);
                LOGGER.log(Level.INFO, "Created new cart for user: {0}", userId);
            }
            
            ShoppingCartDTO cartDTO = shoppingCartMapper.toDto(cart);
            return ResponseEntity.ok(cartDTO);
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid user ID: {0}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving shopping cart", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to add item to cart
     *
     * @param userId ID of the user whose cart to update
     * @param productId ID of the product to add to cart
     * @param quantity Quantity of the product to add
     * @return ResponseEntity containing the added CartItemDTO, or appropriate error response
     */
    @PostMapping("/user/{userId}/items")
    public ResponseEntity<CartItemDTO> addItemToCart(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam int quantity) {
        
        LOGGER.log(Level.INFO, "Request to add product {0} to cart for user: {1} with quantity: {2}",
                new Object[]{productId, userId, quantity});
        
        if (quantity <= 0) {
            LOGGER.log(Level.WARNING, "Invalid quantity: {0}", quantity);
            return ResponseEntity.badRequest().body(null);
        }
        
        try {
            // Get or create cart
            ShoppingCart cart = shoppingCartService.getCartByUserId(userId);
            if (cart == null) {
                cart = shoppingCartService.createCart(userId);
            }
            
            // Add item to cart
            CartItem cartItem = shoppingCartService.addItemToCart(cart.getId(), productId, quantity);
            CartItemDTO cartItemDTO = cartItemMapper.toDto(cartItem);
            
            return new ResponseEntity<>(cartItemDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid argument: {0}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            LOGGER.log(Level.WARNING, "Entity not found: {0}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding item to cart", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to update cart item quantity
     *
     * @param cartItemId ID of the cart item to update
     * @param quantity New quantity for the cart item
     * @return ResponseEntity containing the updated CartItemDTO, or appropriate error response
     */
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartItemDTO> updateItemQuantity(
            @PathVariable Long cartItemId,
            @RequestParam int quantity) {
        
        LOGGER.log(Level.INFO, "Request to update cart item {0} with quantity: {1}",
                new Object[]{cartItemId, quantity});
        
        if (quantity < 0) {
            LOGGER.log(Level.WARNING, "Invalid quantity: {0}", quantity);
            return ResponseEntity.badRequest().body(null);
        }
        
        try {
            // If quantity is 0, remove the item
            if (quantity == 0) {
                shoppingCartService.removeItemFromCart(cartItemId);
                return ResponseEntity.noContent().build();
            }
            
            // Update item quantity
            CartItem updatedCartItem = shoppingCartService.updateCartItemQuantity(cartItemId, quantity);
            CartItemDTO cartItemDTO = cartItemMapper.toDto(updatedCartItem);
            
            return ResponseEntity.ok(cartItemDTO);
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid argument: {0}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            LOGGER.log(Level.WARNING, "Cart item not found: {0}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating cart item quantity", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to remove item from cart
     *
     * @param cartItemId ID of the cart item to remove
     * @return ResponseEntity with no content if successful, or appropriate error response
     */
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<Void> removeItemFromCart(@PathVariable Long cartItemId) {
        LOGGER.log(Level.INFO, "Request to remove cart item: {0}", cartItemId);
        
        try {
            shoppingCartService.removeItemFromCart(cartItemId);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            LOGGER.log(Level.WARNING, "Cart item not found: {0}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error removing item from cart", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * REST endpoint to clear user's cart (remove all items)
     *
     * @param userId ID of the user whose cart to clear
     * @return ResponseEntity with no content if successful, or appropriate error response
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        LOGGER.log(Level.INFO, "Request to clear cart for user: {0}", userId);
        
        try {
            ShoppingCart cart = shoppingCartService.getCartByUserId(userId);
            
            if (cart == null) {
                // If no cart exists, nothing to clear
                return ResponseEntity.noContent().build();
            }
            
            shoppingCartService.clearCart(cart.getId());
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Invalid user ID: {0}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (EntityNotFoundException e) {
            LOGGER.log(Level.WARNING, "Cart not found: {0}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error clearing cart", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Exception handler for EntityNotFoundException
     *
     * @param ex The exception that was thrown
     * @return ResponseEntity with 404 Not Found status
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFound(EntityNotFoundException ex) {
        LOGGER.log(Level.WARNING, "Entity not found: {0}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
    
    /**
     * Exception handler for IllegalArgumentException
     *
     * @param ex The exception that was thrown
     * @return ResponseEntity with 400 Bad Request status
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        LOGGER.log(Level.WARNING, "Invalid argument: {0}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}