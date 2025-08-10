package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.InventoryDTO;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing inventory operations.
 * This interface provides methods to handle inventory-related functionality
 * such as retrieving, creating, updating, and deleting inventory records,
 * as well as performing stock-related operations.
 */
public interface InventoryService {
    
    /**
     * Retrieves all inventory records from the system.
     *
     * @return a list of all inventory items as DTOs
     */
    List<InventoryDTO> getAllInventory();
    
    /**
     * Retrieves an inventory record by its unique identifier.
     *
     * @param id the unique identifier of the inventory record
     * @return an Optional containing the inventory DTO if found, or empty if not found
     */
    Optional<InventoryDTO> getInventoryById(Long id);
    
    /**
     * Retrieves inventory information for a specific product.
     *
     * @param productId the unique identifier of the product
     * @return an Optional containing the inventory DTO if found, or empty if not found
     */
    Optional<InventoryDTO> getInventoryByProductId(Long productId);
    
    /**
     * Creates a new inventory record in the system.
     *
     * @param inventoryDTO the inventory data to create
     * @return the created inventory DTO with assigned ID
     * @throws IllegalArgumentException if the inventory data is invalid
     */
    InventoryDTO createInventory(InventoryDTO inventoryDTO);
    
    /**
     * Updates an existing inventory record.
     *
     * @param id the unique identifier of the inventory record to update
     * @param inventoryDTO the updated inventory data
     * @return the updated inventory DTO
     * @throws IllegalArgumentException if the inventory data is invalid
     * @throws javax.persistence.EntityNotFoundException if the inventory record does not exist
     */
    InventoryDTO updateInventory(Long id, InventoryDTO inventoryDTO);
    
    /**
     * Deletes an inventory record from the system.
     *
     * @param id the unique identifier of the inventory record to delete
     * @throws javax.persistence.EntityNotFoundException if the inventory record does not exist
     */
    void deleteInventory(Long id);
    
    /**
     * Checks if a product is currently in stock.
     *
     * @param productId the unique identifier of the product
     * @return true if the product is in stock (available quantity > 0), false otherwise
     */
    boolean isInStock(Long productId);
    
    /**
     * Gets the current available quantity for a product.
     *
     * @param productId the unique identifier of the product
     * @return the available quantity, or 0 if the product does not exist in inventory
     */
    int getAvailableQuantity(Long productId);
    
    /**
     * Reserves a specified quantity of a product for an order or other purposes.
     * This typically reduces the available quantity without removing the items from inventory.
     *
     * @param productId the unique identifier of the product
     * @param quantity the quantity to reserve
     * @return true if the requested quantity was successfully reserved, false if insufficient stock
     * @throws IllegalArgumentException if quantity is negative
     */
    boolean reserveStock(Long productId, int quantity);
    
    /**
     * Releases previously reserved stock back to available inventory.
     * This is typically used when an order is cancelled or modified.
     *
     * @param productId the unique identifier of the product
     * @param quantity the quantity to release back to inventory
     * @throws IllegalArgumentException if quantity is negative
     */
    void releaseStock(Long productId, int quantity);
    
    /**
     * Adds new stock for a product, increasing its available quantity.
     * This is typically used when new inventory arrives from suppliers.
     *
     * @param productId the unique identifier of the product
     * @param quantity the quantity to add to inventory
     * @return the updated inventory DTO
     * @throws IllegalArgumentException if quantity is negative
     */
    InventoryDTO restockProduct(Long productId, int quantity);
    
    /**
     * Gets a list of products that have low stock and may need reordering.
     * The threshold for "low stock" is typically defined in the implementation.
     *
     * @return a list of inventory DTOs for products with low stock
     */
    List<InventoryDTO> getLowStockProducts();
}