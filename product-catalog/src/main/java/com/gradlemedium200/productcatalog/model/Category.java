package com.gradlemedium200.productcatalog.model;

import com.gradlemedium200.core.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Column;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.CascadeType;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class representing a product category.
 * 
 * This class maintains hierarchical relationships between categories and tracks
 * which products belong to each category.
 */
@Entity
@Table(name = "categories")
@Data
@EqualsAndHashCode(callSuper = true)
public class Category extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "slug", unique = true)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private Category parentCategory;

    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Category> subCategories = new ArrayList<>();

    @OneToMany(mappedBy = "category")
    private List<Product> products = new ArrayList<>();

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    /**
     * Checks if the category has any products.
     * 
     * @return true if the category has one or more products, false otherwise
     */
    public boolean hasProducts() {
        return products != null && !products.isEmpty();
    }

    /**
     * Checks if the category has any sub-categories.
     * 
     * @return true if the category has one or more sub-categories, false otherwise
     */
    public boolean hasSubCategories() {
        return subCategories != null && !subCategories.isEmpty();
    }

    /**
     * Checks if this is a top-level category with no parent.
     * 
     * @return true if this is a top-level category, false otherwise
     */
    public boolean isTopLevel() {
        return parentCategory == null;
    }
    
    /**
     * Adds a sub-category to this category.
     * 
     * @param category the sub-category to add
     */
    public void addSubCategory(Category category) {
        if (category == null) {
            return;
        }
        
        if (subCategories == null) {
            subCategories = new ArrayList<>();
        }
        
        subCategories.add(category);
        category.setParentCategory(this);
    }
    
    /**
     * Removes a sub-category from this category.
     * 
     * @param category the sub-category to remove
     * @return true if the sub-category was removed, false otherwise
     */
    public boolean removeSubCategory(Category category) {
        if (category == null || subCategories == null) {
            return false;
        }
        
        boolean removed = subCategories.remove(category);
        if (removed) {
            category.setParentCategory(null);
        }
        
        return removed;
    }

    /**
     * Adds a product to this category.
     * 
     * @param product the product to add to this category
     */
    public void addProduct(Product product) {
        // TODO: Implement bidirectional relationship management once Product class is available
        if (product != null) {
            if (products == null) {
                products = new ArrayList<>();
            }
            products.add(product);
        }
    }
    
    /**
     * Get the full path of this category, from root to current.
     * 
     * @return String representing path in format "Root > Parent > Child"
     */
    public String getFullPath() {
        // FIXME: This could cause performance issues with deep hierarchies
        // Consider implementing a more efficient algorithm
        StringBuilder path = new StringBuilder(this.name);
        Category current = this.parentCategory;
        
        while (current != null) {
            path.insert(0, current.getName() + " > ");
            current = current.getParentCategory();
        }
        
        return path.toString();
    }
    
    /**
     * Get the subcategories.
     * 
     * @return List of subcategories
     */
    public List<Category> getSubcategories() {
        return this.subCategories;
    }
    
    /**
     * Set the subcategories.
     * 
     * @param subcategories List of subcategories to set
     */
    public void setSubcategories(List<Category> subcategories) {
        this.subCategories = subcategories;
    }
    
    /**
     * Get the category slug.
     * 
     * @return the slug
     */
    public String getSlug() {
        return this.slug;
    }
    
    /**
     * Set the category slug.
     * 
     * @param slug the slug to set
     */
    public void setSlug(String slug) {
        this.slug = slug;
    }
}