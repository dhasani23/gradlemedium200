package com.gradlemedium200.ordermanagement.mapper;

import com.gradlemedium200.ordermanagement.dto.ShippingInfoDTO;
import com.gradlemedium200.ordermanagement.model.ShippingInfo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between ShippingInfo entities and DTOs.
 * This class provides conversion methods between the domain model objects and
 * the data transfer objects used in the API layer.
 */
@Component
public class ShippingInfoMapper {

    /**
     * Converts a ShippingInfo entity to a ShippingInfoDTO.
     *
     * @param shippingInfo The ShippingInfo entity to convert
     * @return The converted ShippingInfoDTO, or null if the input is null
     */
    public ShippingInfoDTO toDTO(ShippingInfo shippingInfo) {
        if (shippingInfo == null) {
            return null;
        }

        ShippingInfoDTO dto = new ShippingInfoDTO();
        
        // Set the ID from the base entity
        dto.setId(shippingInfo.getId());
        
        // Map all the address and shipping details
        dto.setRecipientName(shippingInfo.getRecipientName())
           .setAddressLine1(shippingInfo.getAddressLine1())
           .setAddressLine2(shippingInfo.getAddressLine2())
           .setCity(shippingInfo.getCity())
           .setState(shippingInfo.getState())
           .setPostalCode(shippingInfo.getPostalCode())
           .setCountry(shippingInfo.getCountry())
           .setPhoneNumber(shippingInfo.getPhoneNumber())
           .setShippingMethod(shippingInfo.getShippingMethod())
           .setTrackingNumber(shippingInfo.getTrackingNumber())
           .setEstimatedDeliveryDate(shippingInfo.getEstimatedDeliveryDate());
        
        // Note: We don't map the Order relationship to avoid circular references
        // The OrderMapper will handle this relationship appropriately
        
        return dto;
    }

    /**
     * Converts a ShippingInfoDTO to a ShippingInfo entity.
     * Note: This method doesn't set the order relationship, which should be handled separately.
     *
     * @param shippingInfoDTO The ShippingInfoDTO to convert
     * @return The converted ShippingInfo entity, or null if the input is null
     */
    public ShippingInfo toEntity(ShippingInfoDTO shippingInfoDTO) {
        if (shippingInfoDTO == null) {
            return null;
        }

        ShippingInfo entity = new ShippingInfo();
        
        // Handle ID - this assumes the ID is valid in the database
        // For new entities, this would typically be null
        if (shippingInfoDTO.getId() != null) {
            entity.setId(shippingInfoDTO.getId());
        }
        
        // Map all the address and shipping details
        entity.setRecipientName(shippingInfoDTO.getRecipientName());
        entity.setAddressLine1(shippingInfoDTO.getAddressLine1());
        entity.setAddressLine2(shippingInfoDTO.getAddressLine2());
        entity.setCity(shippingInfoDTO.getCity());
        entity.setState(shippingInfoDTO.getState());
        entity.setPostalCode(shippingInfoDTO.getPostalCode());
        entity.setCountry(shippingInfoDTO.getCountry());
        entity.setPhoneNumber(shippingInfoDTO.getPhoneNumber());
        entity.setShippingMethod(shippingInfoDTO.getShippingMethod());
        entity.setTrackingNumber(shippingInfoDTO.getTrackingNumber());
        entity.setEstimatedDeliveryDate(shippingInfoDTO.getEstimatedDeliveryDate());
        
        // FIXME: The order relationship must be set by the caller
        // This is a JPA requirement for maintaining bidirectional relationships
        
        return entity;
    }
    
    /**
     * Converts a list of ShippingInfo entities to a list of ShippingInfoDTOs.
     *
     * @param shippingInfoList The list of ShippingInfo entities to convert
     * @return A list of converted ShippingInfoDTOs, or an empty list if the input is null
     */
    public List<ShippingInfoDTO> toDTOList(List<ShippingInfo> shippingInfoList) {
        if (shippingInfoList == null) {
            return new ArrayList<>();
        }
        
        return shippingInfoList.stream()
                .filter(Objects::nonNull)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of ShippingInfoDTOs to a list of ShippingInfo entities.
     *
     * @param shippingInfoDTOList The list of ShippingInfoDTOs to convert
     * @return A list of converted ShippingInfo entities, or an empty list if the input is null
     */
    public List<ShippingInfo> toEntityList(List<ShippingInfoDTO> shippingInfoDTOList) {
        if (shippingInfoDTOList == null) {
            return new ArrayList<>();
        }
        
        return shippingInfoDTOList.stream()
                .filter(Objects::nonNull)
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing ShippingInfo entity with values from a ShippingInfoDTO.
     * This is useful for partial updates where you don't want to create a new entity.
     *
     * @param entity The existing ShippingInfo entity to update
     * @param dto The ShippingInfoDTO containing the new values
     * @return The updated ShippingInfo entity
     * @throws IllegalArgumentException if entity is null
     */
    public ShippingInfo updateEntityFromDTO(ShippingInfo entity, ShippingInfoDTO dto) {
        if (entity == null) {
            throw new IllegalArgumentException("Cannot update null ShippingInfo entity");
        }
        
        if (dto == null) {
            return entity;  // Nothing to update
        }
        
        // Update only non-null fields from the DTO
        if (dto.getRecipientName() != null) {
            entity.setRecipientName(dto.getRecipientName());
        }
        
        if (dto.getAddressLine1() != null) {
            entity.setAddressLine1(dto.getAddressLine1());
        }
        
        if (dto.getAddressLine2() != null) {
            entity.setAddressLine2(dto.getAddressLine2());
        }
        
        if (dto.getCity() != null) {
            entity.setCity(dto.getCity());
        }
        
        if (dto.getState() != null) {
            entity.setState(dto.getState());
        }
        
        if (dto.getPostalCode() != null) {
            entity.setPostalCode(dto.getPostalCode());
        }
        
        if (dto.getCountry() != null) {
            entity.setCountry(dto.getCountry());
        }
        
        if (dto.getPhoneNumber() != null) {
            entity.setPhoneNumber(dto.getPhoneNumber());
        }
        
        if (dto.getShippingMethod() != null) {
            entity.setShippingMethod(dto.getShippingMethod());
            // TODO: Recalculate estimated delivery date based on new shipping method
        }
        
        if (dto.getTrackingNumber() != null) {
            entity.setTrackingNumber(dto.getTrackingNumber());
        }
        
        if (dto.getEstimatedDeliveryDate() != null) {
            entity.setEstimatedDeliveryDate(dto.getEstimatedDeliveryDate());
        }
        
        return entity;
    }
}