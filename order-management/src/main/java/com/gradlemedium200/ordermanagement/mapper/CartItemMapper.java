package com.gradlemedium200.ordermanagement.mapper;

import com.gradlemedium200.ordermanagement.model.CartItem;
import com.gradlemedium200.ordermanagement.dto.CartItemDTO;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Mapper class for converting between CartItem entities and DTOs.
 * This class provides methods to transform CartItem entities to CartItemDTOs and vice versa.
 * It also contains utility methods to handle collections of entities/DTOs.
 */
@Component
public class CartItemMapper {

    /**
     * Converts a CartItem entity to a CartItemDTO.
     * Maps all relevant fields from the entity to the corresponding DTO fields.
     *
     * @param cartItem The CartItem entity to convert
     * @return A CartItemDTO containing data from the CartItem entity
     * @throws NullPointerException if cartItem is null
     */
    public CartItemDTO toDto(CartItem cartItem) {
        if (cartItem == null) {
            throw new NullPointerException("CartItem cannot be null");
        }

        CartItemDTO cartItemDTO = new CartItemDTO();
        cartItemDTO.setId(cartItem.getId());
        
        // Set product related information
        if (cartItem.getProduct() != null) {
            cartItemDTO.setProductId(cartItem.getProduct().getId());
            cartItemDTO.setProductName(cartItem.getProduct().getName());
            cartItemDTO.setPrice(cartItem.getProduct().getPrice());
        }
        
        cartItemDTO.setQuantity(cartItem.getQuantity());
        cartItemDTO.setTotalPrice(cartItem.getTotalPrice());
        
        return cartItemDTO;
    }
    
    /**
     * Alias for toDto method to maintain compatibility with both naming conventions
     */
    public CartItemDTO toDTO(CartItem cartItem) {
        return toDto(cartItem);
    }

    /**
     * Converts a CartItemDTO to a CartItem entity.
     * Note that this method does not fully populate the CartItem entity.
     * The shopping cart reference and product reference must be set separately.
     *
     * @param cartItemDTO The CartItemDTO to convert
     * @return A partially populated CartItem entity
     * @throws NullPointerException if cartItemDTO is null
     */
    public CartItem toEntity(CartItemDTO cartItemDTO) {
        if (cartItemDTO == null) {
            throw new NullPointerException("CartItemDTO cannot be null");
        }

        CartItem cartItem = new CartItem();
        cartItem.setId(cartItemDTO.getId());
        cartItem.setQuantity(cartItemDTO.getQuantity());
        cartItem.setTotalPrice(cartItemDTO.getTotalPrice());
        
        // Note: The product and shopping cart references need to be set separately
        // as they require entity retrieval from their respective repositories
        
        // FIXME: Handle setting the product reference properly
        // This should typically be done in the service layer by fetching the product entity
        
        // FIXME: Handle setting the shopping cart reference properly
        // This should typically be done in the service layer by fetching the shopping cart entity
        
        // Set the added date if it's a new entity (no ID)
        if (cartItemDTO.getId() == null) {
            cartItem.setAddedDate(java.time.LocalDateTime.now());
        }
        
        return cartItem;
    }

    /**
     * Converts a list of CartItem entities to a list of CartItemDTOs.
     * This method applies the toDTO conversion to each element in the list.
     *
     * @param cartItems List of CartItem entities to convert
     * @return List of CartItemDTO objects
     * @throws NullPointerException if cartItems is null
     */
    public List<CartItemDTO> toDtoList(List<CartItem> cartItems) {
        if (cartItems == null) {
            throw new NullPointerException("CartItem list cannot be null");
        }
        
        // Using Java 8 streams to map each CartItem to CartItemDTO
        return cartItems.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Alias for toDtoList method to maintain compatibility with both naming conventions
     */
    public List<CartItemDTO> toDTOList(List<CartItem> cartItems) {
        return toDtoList(cartItems);
    }
    
    /**
     * Converts a list of CartItemDTOs to a list of CartItem entities.
     * This is a convenience method not required by the specification but
     * added for completeness.
     * 
     * @param cartItemDTOs List of CartItemDTO objects to convert
     * @return List of CartItem entities
     * @throws NullPointerException if cartItemDTOs is null
     */
    public List<CartItem> toEntityList(List<CartItemDTO> cartItemDTOs) {
        if (cartItemDTOs == null) {
            throw new NullPointerException("CartItemDTO list cannot be null");
        }
        
        List<CartItem> cartItems = new ArrayList<>(cartItemDTOs.size());
        for (CartItemDTO dto : cartItemDTOs) {
            cartItems.add(toEntity(dto));
        }
        
        return cartItems;
    }
    
    /**
     * Updates an existing CartItem entity with data from a CartItemDTO.
     * This is a utility method that can be useful in service implementations.
     * 
     * @param existingEntity The existing CartItem entity to update
     * @param dto The CartItemDTO containing the new data
     * @return The updated CartItem entity
     * @throws NullPointerException if either parameter is null
     */
    public CartItem updateEntityFromDTO(CartItem existingEntity, CartItemDTO dto) {
        if (existingEntity == null || dto == null) {
            throw new NullPointerException("Both existing entity and DTO must not be null");
        }
        
        existingEntity.setQuantity(dto.getQuantity());
        // TODO: Consider whether other fields should be updated here
        
        // Recalculate the total price based on the updated quantity
        existingEntity.calculateTotalPrice();
        
        return existingEntity;
    }
}