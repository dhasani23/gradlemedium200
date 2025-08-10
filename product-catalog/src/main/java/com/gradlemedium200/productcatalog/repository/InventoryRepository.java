package com.gradlemedium200.productcatalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gradlemedium200.productcatalog.model.Inventory;
import com.gradlemedium200.productcatalog.model.Product;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Inventory entities.
 * 
 * This interface provides standard CRUD operations for Inventory entities through JpaRepository
 * and defines custom query methods to support inventory management operations.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    /**
     * Finds inventory information for a specific product.
     *
     * @param product The product whose inventory to find
     * @return An Optional containing the inventory if found, or empty if not found
     */
    Optional<Inventory> findByProduct(Product product);
    
    /**
     * Finds inventories with available quantity below or equal to a threshold.
     * Useful for identifying products that may need restocking soon.
     *
     * @param threshold The maximum quantity threshold
     * @return A list of inventory records that meet the criteria
     */
    List<Inventory> findByQuantityAvailableLessThanEqual(int threshold);
    
    /**
     * Finds inventories with available quantity above a threshold.
     * Useful for identifying well-stocked products.
     *
     * @param threshold The minimum quantity threshold
     * @return A list of inventory records that meet the criteria
     */
    List<Inventory> findByQuantityAvailableGreaterThan(int threshold);
    
    /**
     * Finds inventories by location code.
     * Useful for checking stock at specific warehouse or store locations.
     *
     * @param locationCode The storage location code to search for
     * @return A list of inventory records at the specified location
     */
    List<Inventory> findByLocationCode(String locationCode);
    
    /**
     * Finds inventories that need to be reordered based on available quantity and reorder point.
     * This query identifies products where:
     * 1. The available quantity is at or below a specified level, AND
     * 2. The reorder point is set above a specified level
     * 
     * This is typically used to generate reorder reports.
     *
     * @param quantity The maximum available quantity threshold
     * @param reorderPoint The minimum reorder point threshold
     * @return A list of inventory records that need reordering
     */
    List<Inventory> findByQuantityAvailableLessThanEqualAndReorderPointGreaterThan(int quantity, int reorderPoint);
    
    // TODO: Add method to find inventories with zero stock
    
    // FIXME: Consider adding query method to find items that have been reserved for too long
}