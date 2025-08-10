package com.gradlemedium200.ordermanagement.mapper;

import com.gradlemedium200.ordermanagement.model.OrderItem;
import com.gradlemedium200.ordermanagement.dto.OrderItemDTO;
import com.gradlemedium200.productcatalog.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between OrderItem entities and DTOs.
 * This class provides methods to convert OrderItem entities to OrderItemDTOs and vice versa,
 * as well as conversion for collections of these objects.
 * 
 * @author GradleMedium200 Team
 */
public class OrderItemMapper {
    
    /**
     * Converts an OrderItem entity to an OrderItemDTO.
     * 
     * @param orderItem The OrderItem entity to convert
     * @return The corresponding OrderItemDTO or null if the input is null
     */
    public OrderItemDTO toDTO(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }
        
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        
        // Extract product information
        if (orderItem.getProduct() != null) {
            dto.setProductId(orderItem.getProduct().getId());
            dto.setProductName(orderItem.getProduct().getName());
        }
        
        dto.setQuantity(orderItem.getQuantity());
        dto.setPricePerUnit(orderItem.getPricePerUnit());
        dto.setTotalPrice(orderItem.getTotalPrice());
        
        return dto;
    }
    
    /**
     * Converts an OrderItemDTO to an OrderItem entity.
     * Note: This method creates a new OrderItem but does not set the Order relationship.
     * The order association should be handled by the caller.
     * 
     * @param orderItemDTO The OrderItemDTO to convert
     * @return The corresponding OrderItem entity or null if the input is null
     */
    public OrderItem toEntity(OrderItemDTO orderItemDTO) {
        if (orderItemDTO == null) {
            return null;
        }
        
        OrderItem entity = new OrderItem();
        entity.setId(orderItemDTO.getId());
        
        // FIXME: Requires actual Product object which should be fetched from a ProductService
        // Currently creating a minimal Product to maintain the relationship
        if (orderItemDTO.getProductId() != null) {
            Product product = new Product();
            product.setId(orderItemDTO.getProductId());
            product.setName(orderItemDTO.getProductName());
            product.setPrice(orderItemDTO.getPricePerUnit());
            entity.setProduct(product);
        }
        
        entity.setQuantity(orderItemDTO.getQuantity());
        entity.setPricePerUnit(orderItemDTO.getPricePerUnit());
        entity.setTotalPrice(orderItemDTO.getTotalPrice());
        
        // TODO: Consider validating if totalPrice matches calculated price (quantity * pricePerUnit)
        
        return entity;
    }
    
    /**
     * Converts a list of OrderItem entities to a list of OrderItemDTOs.
     * 
     * @param orderItems The list of OrderItem entities to convert
     * @return A list of corresponding OrderItemDTOs or an empty list if the input is null
     */
    public List<OrderItemDTO> toDTOList(List<OrderItem> orderItems) {
        if (orderItems == null) {
            return Collections.emptyList();
        }
        
        return orderItems.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of OrderItemDTOs to a list of OrderItem entities.
     * Note: As with toEntity(), the Order relationship is not set.
     * 
     * @param orderItemDTOs The list of OrderItemDTOs to convert
     * @return A list of corresponding OrderItem entities or an empty list if the input is null
     */
    public List<OrderItem> toEntityList(List<OrderItemDTO> orderItemDTOs) {
        if (orderItemDTOs == null) {
            return Collections.emptyList();
        }
        
        return orderItemDTOs.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing OrderItem entity with data from an OrderItemDTO.
     * This method is useful for partial updates without creating new instances.
     * 
     * @param entity The existing OrderItem entity to update
     * @param dto The OrderItemDTO containing the new data
     */
    public void updateEntityFromDTO(OrderItem entity, OrderItemDTO dto) {
        if (entity == null || dto == null) {
            return;
        }
        
        // Update only non-null fields from the DTO
        if (dto.getQuantity() > 0) {
            entity.setQuantity(dto.getQuantity());
        }
        
        if (dto.getPricePerUnit() != null) {
            entity.setPricePerUnit(dto.getPricePerUnit());
        }
        
        // Recalculate the total price after updates
        entity.setTotalPrice(entity.calculateTotalPrice());
    }
}