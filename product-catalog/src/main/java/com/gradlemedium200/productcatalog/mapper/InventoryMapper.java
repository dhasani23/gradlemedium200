package com.gradlemedium200.productcatalog.mapper;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.gradlemedium200.productcatalog.model.Inventory;
import com.gradlemedium200.productcatalog.dto.InventoryDTO;
import com.gradlemedium200.productcatalog.repository.ProductRepository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class responsible for converting between Inventory entities and InventoryDTOs.
 * This provides a clear separation between the internal domain model and the
 * external data transfer objects used by API clients.
 */
@Component
public class InventoryMapper {

    private final ProductRepository productRepository;

    /**
     * Constructor for dependency injection.
     * 
     * @param productRepository Repository for Product entities
     */
    @Autowired
    public InventoryMapper(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Converts an Inventory entity to an InventoryDTO.
     * Includes product information to make the DTO self-contained.
     * 
     * @param inventory The Inventory entity to convert
     * @return A populated InventoryDTO
     */
    public InventoryDTO toDTO(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        InventoryDTO dto = new InventoryDTO();
        dto.setId(inventory.getId());
        dto.setQuantityAvailable(inventory.getQuantityAvailable());
        dto.setReservedQuantity(inventory.getReservedQuantity());
        dto.setReorderPoint(inventory.getReorderPoint());
        dto.setReorderQuantity(inventory.getReorderQuantity());
        dto.setLastRestockDate(inventory.getLastRestockDate());
        dto.setLocationCode(inventory.getLocationCode());
        
        // Calculate and set if reordering is needed
        dto.setNeedsReorder(inventory.needsReorder());
        
        // Set product information if available
        if (inventory.getProduct() != null) {
            dto.setProductId(inventory.getProduct().getId());
            dto.setProductName(inventory.getProduct().getName());
            dto.setProductSku(inventory.getProduct().getSku());
        }
        
        return dto;
    }

    /**
     * Converts a list of Inventory entities to a list of InventoryDTOs.
     * Useful for batch processing of inventory records.
     * 
     * @param inventories The list of Inventory entities to convert
     * @return A list of populated InventoryDTOs
     */
    public List<InventoryDTO> toDTOList(List<Inventory> inventories) {
        if (inventories == null) {
            return Collections.emptyList();
        }
        
        return inventories.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts an InventoryDTO to an Inventory entity.
     * Note that this attempts to resolve the product relationship using the repository.
     * 
     * @param inventoryDTO The InventoryDTO to convert
     * @return An Inventory entity with fields populated
     */
    public Inventory toEntity(InventoryDTO inventoryDTO) {
        if (inventoryDTO == null) {
            return null;
        }

        Inventory inventory = new Inventory();
        
        // Try to populate the product relationship if productId is provided
        if (inventoryDTO.getProductId() != null) {
            // This might return Optional.empty if product doesn't exist
            productRepository.findById(inventoryDTO.getProductId())
                .ifPresent(inventory::setProduct);
        }
        
        // Populate other fields using the common update method
        updateEntityFromDTO(inventoryDTO, inventory);
        
        return inventory;
    }

    /**
     * Updates an Inventory entity with values from an InventoryDTO.
     * This method doesn't modify the ID or product relationship unless explicitly needed.
     * 
     * @param inventoryDTO The source InventoryDTO with updated values
     * @param inventory The target Inventory entity to update
     */
    public void updateEntityFromDTO(InventoryDTO inventoryDTO, Inventory inventory) {
        if (inventoryDTO == null || inventory == null) {
            return;
        }
        
        // Don't update the ID - that should be managed by the persistence layer
        inventory.setQuantityAvailable(inventoryDTO.getQuantityAvailable());
        inventory.setReservedQuantity(inventoryDTO.getReservedQuantity());
        inventory.setReorderPoint(inventoryDTO.getReorderPoint());
        inventory.setReorderQuantity(inventoryDTO.getReorderQuantity());
        inventory.setLastRestockDate(inventoryDTO.getLastRestockDate());
        inventory.setLocationCode(inventoryDTO.getLocationCode());
        
        // Only update product relationship if explicitly requested and product was found
        if (inventoryDTO.getProductId() != null && 
            (inventory.getProduct() == null || !inventory.getProduct().getId().equals(inventoryDTO.getProductId()))) {
            
            // FIXME: Consider error handling if product is not found
            productRepository.findById(inventoryDTO.getProductId())
                .ifPresent(inventory::setProduct);
        }
        
        // TODO: Add validation to ensure inventory values are non-negative
        // TODO: Consider adding checks for consistency between available and reserved quantities
    }
}