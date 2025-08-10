package com.gradlemedium200.productcatalog.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Inventory entities.
 * Used for transferring inventory data between service and controller layers.
 * Represents the current stock levels and inventory management attributes for products.
 */
@Data
public class InventoryDTO {
    
    /**
     * ID of the inventory record
     */
    private Long id;
    
    /**
     * ID of the associated product
     */
    private Long productId;
    
    /**
     * Name of the associated product
     */
    private String productName;
    
    /**
     * SKU of the associated product
     */
    private String productSku;
    
    /**
     * Current quantity available in stock
     */
    private int quantityAvailable;
    
    /**
     * Quantity reserved for pending orders
     */
    private int reservedQuantity;
    
    /**
     * Quantity at which to reorder this product
     */
    private int reorderPoint;
    
    /**
     * Quantity to order when reordering
     */
    private int reorderQuantity;
    
    /**
     * Date and time of the last restock
     */
    private LocalDateTime lastRestockDate;
    
    /**
     * Storage location code
     */
    private String locationCode;
    
    /**
     * Flag indicating if the product needs to be reordered
     */
    private boolean needsReorder;
    
    /**
     * Calculates the actual available quantity (total minus reserved)
     * @return The actual available quantity for orders
     */
    public int getActualAvailableQuantity() {
        return quantityAvailable - reservedQuantity;
    }
    
    /**
     * Determines if stock is running low but not yet at reorder point
     * @return true if stock is below 20% above reorder point
     */
    public boolean isLowStock() {
        // Consider low stock if within 20% of reorder point but not yet at reorder point
        return quantityAvailable > reorderPoint && 
               quantityAvailable <= (reorderPoint * 1.2);
    }
    
    /**
     * Calculates days of inventory based on average daily usage
     * This is a placeholder - in a real application this would use sales data
     * 
     * @param averageDailyUsage The average daily usage of this product
     * @return Estimated days of inventory remaining
     */
    public int calculateDaysOfInventory(int averageDailyUsage) {
        // TODO: Implement calculation based on real sales data from order history
        if (averageDailyUsage <= 0) {
            return Integer.MAX_VALUE; // Avoid division by zero
        }
        return quantityAvailable / averageDailyUsage;
    }
    
    /**
     * Updates the needsReorder flag based on current inventory levels
     */
    public void updateReorderStatus() {
        this.needsReorder = (quantityAvailable <= reorderPoint);
    }
    
    /**
     * FIXME: Current inventory calculations don't account for items in transit
     * Should include items that have been ordered but not yet received
     */
}