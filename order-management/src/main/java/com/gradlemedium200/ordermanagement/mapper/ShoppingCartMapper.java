package com.gradlemedium200.ordermanagement.mapper;

import com.gradlemedium200.ordermanagement.dto.ShoppingCartDTO;
import com.gradlemedium200.ordermanagement.model.ShoppingCart;
import com.gradlemedium200.ordermanagement.model.CartItem;
import com.gradlemedium200.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between ShoppingCart entities and DTOs.
 * This class is responsible for transforming ShoppingCart domain objects
 * to/from their DTO representations to be used in API communications.
 */
@Component
public class ShoppingCartMapper {

    private final CartItemMapper cartItemMapper;
    private final UserService userService;
    
    /**
     * Constructor for dependency injection
     *
     * @param cartItemMapper Mapper for cart items
     * @param userService Service for user operations
     */
    @Autowired
    public ShoppingCartMapper(CartItemMapper cartItemMapper, UserService userService) {
        this.cartItemMapper = cartItemMapper;
        this.userService = userService;
    }
    
    /**
     * Converts a ShoppingCart entity to a ShoppingCartDTO
     *
     * @param shoppingCart The ShoppingCart entity to convert
     * @return The corresponding ShoppingCartDTO
     */
    public ShoppingCartDTO toDTO(ShoppingCart shoppingCart) {
        if (shoppingCart == null) {
            return null;
        }
        
        ShoppingCartDTO dto = new ShoppingCartDTO();
        
        // Set basic properties
        dto.setId(shoppingCart.getId());
        dto.setUserId(shoppingCart.getUserId());
        dto.setLastUpdated(shoppingCart.getLastUpdated());
        dto.setTotalItems(shoppingCart.getTotalItems());
        dto.setTotalAmount(shoppingCart.getTotalAmount());
        
        // Map cart items
        if (shoppingCart.getCartItems() != null) {
            dto.setCartItems(cartItemMapper.toDtoList(shoppingCart.getCartItems()));
        } else {
            dto.setCartItems(new ArrayList<>());
        }
        
        return dto;
    }
    
    /**
     * Alias for toDTO to maintain compatibility with different naming conventions
     */
    public ShoppingCartDTO toDto(ShoppingCart shoppingCart) {
        return toDTO(shoppingCart);
    }
    
    /**
     * Converts a ShoppingCartDTO to a ShoppingCart entity
     *
     * @param shoppingCartDTO The ShoppingCartDTO to convert
     * @return The corresponding ShoppingCart entity
     */
    public ShoppingCart toEntity(ShoppingCartDTO shoppingCartDTO) {
        if (shoppingCartDTO == null) {
            return null;
        }
        
        ShoppingCart entity = new ShoppingCart();
        
        // Set basic properties
        entity.setId(shoppingCartDTO.getId());
        entity.setUserId(shoppingCartDTO.getUserId());
        entity.setLastUpdated(shoppingCartDTO.getLastUpdated());
        entity.setTotalItems(shoppingCartDTO.getTotalItems());
        entity.setTotalAmount(shoppingCartDTO.getTotalAmount());
        
        // Try to load the user if a userId is available
        // This is optional as the user might be set later or by the service
        if (shoppingCartDTO.getUserId() != null) {
            try {
                entity.setUser(userService.getUserById(shoppingCartDTO.getUserId()));
            } catch (Exception e) {
                // User will be null if not found or if service call fails
                // FIXME: Consider how to handle user not found scenario
            }
        }
        
        // Map cart items
        if (shoppingCartDTO.getCartItems() != null) {
            List<CartItem> cartItems = cartItemMapper.toEntityList(shoppingCartDTO.getCartItems());
            
            // Set bidirectional relationship
            cartItems.forEach(item -> item.setShoppingCart(entity));
            entity.setCartItems(cartItems);
        }
        
        return entity;
    }
    
    /**
     * Updates an existing ShoppingCart entity with data from a ShoppingCartDTO.
     * This is useful for partial updates without replacing the entire entity.
     *
     * @param entity The existing ShoppingCart entity to update
     * @param dto The ShoppingCartDTO with the new data
     * @return The updated ShoppingCart entity
     */
    public ShoppingCart updateEntityFromDto(ShoppingCart entity, ShoppingCartDTO dto) {
        if (entity == null || dto == null) {
            return entity;
        }
        
        // Only update fields that are typically allowed to be updated
        // ID and user references are typically not updated after creation
        entity.setLastUpdated(dto.getLastUpdated());
        
        // Handle cart items - this is more complex due to the bidirectional relationship
        if (dto.getCartItems() != null) {
            // Clear existing items and add new ones
            entity.getCartItems().clear();
            
            List<CartItem> cartItems = dto.getCartItems().stream()
                .map(cartItemMapper::toEntity)
                .collect(Collectors.toList());
                
            // Set bidirectional relationship
            cartItems.forEach(item -> item.setShoppingCart(entity));
            entity.getCartItems().addAll(cartItems);
        }
        
        // Recalculate totals based on the items
        entity.calculateTotals();
        
        return entity;
    }
    
    /**
     * Converts a list of ShoppingCart entities to a list of ShoppingCartDTOs
     *
     * @param entities The list of ShoppingCart entities to convert
     * @return The corresponding list of ShoppingCartDTOs
     */
    public List<ShoppingCartDTO> toDtoList(List<ShoppingCart> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }
        
        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of ShoppingCartDTOs to a list of ShoppingCart entities
     *
     * @param dtos The list of ShoppingCartDTOs to convert
     * @return The corresponding list of ShoppingCart entities
     */
    public List<ShoppingCart> toEntityList(List<ShoppingCartDTO> dtos) {
        if (dtos == null) {
            return new ArrayList<>();
        }
        
        return dtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}