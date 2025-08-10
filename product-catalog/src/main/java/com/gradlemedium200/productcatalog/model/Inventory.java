package com.gradlemedium200.productcatalog.model;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Column;
import javax.persistence.OneToOne;
import javax.persistence.JoinColumn;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.EqualsAndHashCode;

import com.gradlemedium200.core.model.BaseEntity;

/**
 * Entity class representing product inventory data.
 * Tracks stock levels, reservation status, and reordering information
 * for products in the catalog.
 */
@Entity
@Table(name = "inventories")
@Data
@EqualsAndHashCode(callSuper = true)
public class Inventory extends BaseEntity {

    /**
     * Product associated with this inventory record.
     * One-to-one relationship with the Product entity.
     */
    @OneToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Current quantity available in stock.
     * This represents the total physical inventory that is not reserved.
     */
    @Column(name = "quantity_available", nullable = false)
    private int quantityAvailable;

    /**
     * Quantity reserved for pending orders.
     * These items are physically in stock but committed to orders
     * that have not yet been fulfilled.
     */
    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    /**
     * Quantity at which to reorder this product.
     * When available inventory falls below this level,
     * a reorder should be triggered.
     */
    @Column(name = "reorder_point", nullable = false)
    private int reorderPoint;

    /**
     * Quantity to order when reordering.
     * Standard order quantity when inventory needs to be replenished.
     */
    @Column(name = "reorder_quantity", nullable = false)
    private int reorderQuantity;

    /**
     * Date and time of the last restock.
     * Tracks when inventory was last replenished.
     */
    @Column(name = "last_restock_date")
    private LocalDateTime lastRestockDate;

    /**
     * Storage location code.
     * Physical warehouse location where the product is stored.
     */
    @Column(name = "location_code", length = 50)
    private String locationCode;

    /**
     * Returns the actual available quantity (total minus reserved).
     * This represents the quantity that is available for new orders.
     * 
     * @return the actual available quantity
     */
    public int getAvailableQuantity() {
        return quantityAvailable - reservedQuantity;
    }

    /**
     * Attempts to reserve a quantity of the product.
     * This method will check if the requested quantity is available
     * and if so, will reserve it for an order.
     * 
     * @param quantity the quantity to reserve
     * @return true if reservation was successful, false otherwise
     */
    public boolean reserve(int quantity) {
        // Validate quantity
        if (quantity <= 0) {
            // Cannot reserve zero or negative quantity
            return false;
        }
        
        // Check if enough inventory is available
        if (getAvailableQuantity() >= quantity) {
            reservedQuantity += quantity;
            return true;
        }
        
        // Not enough available inventory
        return false;
    }

    /**
     * Releases a reserved quantity back to available inventory.
     * This is used when an order is canceled or a reservation expires.
     * 
     * @param quantity the quantity to release
     */
    public void release(int quantity) {
        // Validate quantity
        if (quantity <= 0) {
            return;
        }
        
        // Ensure we don't release more than was reserved
        int toRelease = Math.min(quantity, reservedQuantity);
        reservedQuantity -= toRelease;
        
        // FIXME: Consider adding logging for cases where quantity > reservedQuantity
    }

    /**
     * Adds quantity to the available inventory.
     * Updates the lastRestockDate to the current time.
     * 
     * @param quantity the quantity to add to inventory
     */
    public void restock(int quantity) {
        if (quantity <= 0) {
            return;
        }
        
        quantityAvailable += quantity;
        lastRestockDate = LocalDateTime.now();
        
        // TODO: Consider adding an audit trail for inventory changes
    }

    /**
     * Checks if the product needs to be reordered.
     * A product needs reordering when its available quantity falls
     * below the reorder point.
     * 
     * @return true if product needs to be reordered, false otherwise
     */
    public boolean needsReorder() {
        return getAvailableQuantity() <= reorderPoint;
    }
}