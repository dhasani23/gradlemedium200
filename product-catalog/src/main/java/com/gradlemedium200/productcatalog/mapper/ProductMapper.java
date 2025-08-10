package com.gradlemedium200.productcatalog.mapper;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.productcatalog.dto.ProductDTO;
import com.gradlemedium200.productcatalog.service.InventoryService;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class responsible for converting between Product entities and ProductDTOs.
 * This provides a clear separation between the internal domain model and the
 * external data transfer objects.
 */
@Component
public class ProductMapper {

    private final InventoryService inventoryService;

    /**
     * Constructor for dependency injection.
     * 
     * @param inventoryService Service for checking product inventory
     */
    @Autowired
    public ProductMapper(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Converts a Product entity to a ProductDTO.
     * Populates inventory-related fields using the InventoryService.
     * 
     * @param product The Product entity to convert
     * @return A populated ProductDTO
     */
    public ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getSku());
        dto.setBasePrice(product.getBasePrice());
        dto.setDiscountedPrice(product.getDiscountedPrice());
        dto.setImageUrl(product.getImageUrl());
        dto.setWeight(product.getWeight());
        dto.setDimensions(product.getDimensions());
        dto.setActive(product.isActive());
        dto.setAverageRating(product.getAverageRating());
        
        // Set category information if available
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
        
        // Set review count if available
        if (product.getReviews() != null) {
            dto.setReviewCount(product.getReviews().size());
        } else {
            dto.setReviewCount(0);
        }
        
        // Get inventory information using inventoryService
        try {
            boolean inStock = inventoryService.isInStock(product.getId());
            int stockQuantity = inventoryService.getAvailableQuantity(product.getId());
            
            dto.setInStock(inStock);
            dto.setStockQuantity(stockQuantity);
        } catch (Exception e) {
            // FIXME: Improve error handling for inventory service failures
            dto.setInStock(false);
            dto.setStockQuantity(0);
        }
        
        return dto;
    }

    /**
     * Converts a list of Product entities to a list of ProductDTOs.
     * 
     * @param products The list of Product entities to convert
     * @return A list of ProductDTOs
     */
    public List<ProductDTO> toDTOList(List<Product> products) {
        if (products == null) {
            return Collections.emptyList();
        }
        
        return products.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts a ProductDTO to a Product entity.
     * Note that this doesn't populate relationships that require database lookups.
     * For a complete entity, those relationships should be populated separately.
     * 
     * @param productDTO The ProductDTO to convert
     * @return A Product entity with basic fields populated
     */
    public Product toEntity(ProductDTO productDTO) {
        if (productDTO == null) {
            return null;
        }

        Product product = new Product();
        updateEntityFromDTO(productDTO, product);
        return product;
    }

    /**
     * Updates a Product entity with values from a ProductDTO.
     * This method doesn't modify the ID or relationships that require database lookups.
     * 
     * @param productDTO The source ProductDTO with updated values
     * @param product The target Product entity to update
     */
    public void updateEntityFromDTO(ProductDTO productDTO, Product product) {
        if (productDTO == null || product == null) {
            return;
        }
        
        // Don't update the ID - that should be managed by the persistence layer
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setSku(productDTO.getSku());
        product.setBasePrice(productDTO.getBasePrice());
        product.setImageUrl(productDTO.getImageUrl());
        product.setWeight(productDTO.getWeight());
        product.setDimensions(productDTO.getDimensions());
        product.setActive(productDTO.isActive());
        
        // NOTE: Category relationship should be managed separately
        // NOTE: Reviews relationship should be managed separately
        
        // TODO: Consider if any additional validation is needed here
    }
}