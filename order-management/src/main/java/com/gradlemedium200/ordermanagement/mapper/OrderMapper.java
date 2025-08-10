package com.gradlemedium200.ordermanagement.mapper;

import com.gradlemedium200.ordermanagement.model.Order;
import com.gradlemedium200.ordermanagement.dto.OrderDTO;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Mapper class responsible for converting between Order entities and DTOs.
 * This mapper handles the transformation of data between the domain model and the
 * data transfer objects used in the API layer.
 */
@Component
public class OrderMapper {

    private final OrderItemMapper orderItemMapper;
    private final ShippingInfoMapper shippingInfoMapper;

    /**
     * Constructor for OrderMapper.
     *
     * @param orderItemMapper    Mapper for order items
     * @param shippingInfoMapper Mapper for shipping information
     */
    @Autowired
    public OrderMapper(OrderItemMapper orderItemMapper, ShippingInfoMapper shippingInfoMapper) {
        this.orderItemMapper = orderItemMapper;
        this.shippingInfoMapper = shippingInfoMapper;
    }

    /**
     * Converts an Order entity to an OrderDTO.
     *
     * @param order The Order entity to convert
     * @return The converted OrderDTO, or null if the input is null
     */
    public OrderDTO toDTO(Order order) {
        if (order == null) {
            return null;
        }

        OrderDTO orderDTO = new OrderDTO();
        orderDTO.setOrderId(order.getOrderId());
        orderDTO.setUserId(order.getUser() != null ? order.getUser().getId() : null);
        orderDTO.setOrderDate(order.getOrderDate());
        orderDTO.setOrderStatus(order.getOrderStatus());
        
        // Convert order items using the OrderItemMapper
        if (order.getOrderItems() != null) {
            orderDTO.setOrderItems(orderItemMapper.toDTOList(order.getOrderItems()));
        }
        
        // Convert shipping info using the ShippingInfoMapper
        if (order.getShippingInfo() != null) {
            orderDTO.setShippingInfo(shippingInfoMapper.toDTO(order.getShippingInfo()));
        }
        
        // Copy financial details
        orderDTO.setSubtotal(order.getSubtotal());
        orderDTO.setTax(order.getTax());
        orderDTO.setShippingCost(order.getShippingCost());
        orderDTO.setDiscount(order.getDiscount());
        orderDTO.setTotalAmount(order.getTotalAmount());
        
        return orderDTO;
    }
    
    /**
     * Alias for toDTO method to maintain compatibility with different naming conventions.
     *
     * @param order The Order entity to convert
     * @return The converted OrderDTO, or null if the input is null
     */
    public OrderDTO toDto(Order order) {
        return toDTO(order);
    }

    /**
     * Converts an OrderDTO to an Order entity.
     * Note: This method does not fully populate relationships and should be used with caution.
     * 
     * @param orderDTO The OrderDTO to convert
     * @return The converted Order entity, or null if the input is null
     * @throws IllegalArgumentException if required fields are missing
     */
    public Order toEntity(OrderDTO orderDTO) {
        if (orderDTO == null) {
            return null;
        }
        
        Order order = new Order();
        order.setOrderId(orderDTO.getOrderId());
        order.setOrderDate(orderDTO.getOrderDate());
        order.setOrderStatus(orderDTO.getOrderStatus());
        
        // Note: User entity needs to be set separately as we only have the ID
        // FIXME: This requires a UserService to properly fetch the User entity
        
        // Convert order items if they exist
        if (orderDTO.getOrderItems() != null) {
            order.setOrderItems(orderItemMapper.toEntityList(orderDTO.getOrderItems()));
            // TODO: Set bidirectional relationship for order items
        }
        
        // Convert shipping info if it exists
        if (orderDTO.getShippingInfo() != null) {
            order.setShippingInfo(shippingInfoMapper.toEntity(orderDTO.getShippingInfo()));
            // Set bidirectional relationship
            order.getShippingInfo().setOrder(order);
        }
        
        // Copy financial details
        order.setSubtotal(orderDTO.getSubtotal());
        order.setTax(orderDTO.getTax());
        order.setShippingCost(orderDTO.getShippingCost());
        order.setDiscount(orderDTO.getDiscount());
        order.setTotalAmount(orderDTO.getTotalAmount());
        
        return order;
    }

    /**
     * Converts a list of Order entities to a list of OrderDTOs.
     *
     * @param orders The list of Order entities to convert
     * @return A list of converted OrderDTOs, or an empty list if the input is null
     */
    public List<OrderDTO> toDTOList(List<Order> orders) {
        if (orders == null) {
            return new ArrayList<>();
        }
        
        return orders.stream()
                .filter(Objects::nonNull)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper method to convert a list of OrderDTOs to a list of Order entities.
     * This method is not part of the interface requirements but is useful for internal operations.
     * 
     * @param orderDTOs The list of OrderDTOs to convert
     * @return A list of converted Order entities, or an empty list if the input is null
     */
    public List<Order> toEntityList(List<OrderDTO> orderDTOs) {
        if (orderDTOs == null) {
            return new ArrayList<>();
        }
        
        return orderDTOs.stream()
                .filter(Objects::nonNull)
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}