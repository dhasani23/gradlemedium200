package com.gradlemedium200.productcatalog.mapper;

import com.gradlemedium200.productcatalog.dto.CategoryDTO;
import com.gradlemedium200.productcatalog.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Category entities and DTOs.
 * Provides functionality to transform Category objects to CategoryDTOs and vice versa.
 */
@Component
public class CategoryMapper {

    /**
     * Converts a Category entity to a CategoryDTO.
     * This version does not include subcategories by default.
     *
     * @param category The Category entity to convert
     * @return A new CategoryDTO populated with data from the entity
     */
    public CategoryDTO toDTO(Category category) {
        return toDTO(category, false);
    }

    /**
     * Converts a Category entity to a CategoryDTO with option to include subcategories.
     *
     * @param category The Category entity to convert
     * @param includeSubcategories Flag to determine if subcategories should be included
     * @return A new CategoryDTO populated with data from the entity
     */
    public CategoryDTO toDTO(Category category, boolean includeSubcategories) {
        if (category == null) {
            return null;
        }

        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setSlug(category.getSlug());
        dto.setActive(category.isActive());
        
        // Only process subcategories if requested to avoid infinite recursion
        if (includeSubcategories && category.getSubcategories() != null && !category.getSubcategories().isEmpty()) {
            dto.setSubcategories(toDTOList(category.getSubcategories()));
        }
        
        // Set parent category reference (if exists) without its subcategories to prevent recursion
        if (category.getParentCategory() != null) {
            dto.setParentCategoryId(category.getParentCategory().getId());
        }

        return dto;
    }

    /**
     * Converts a list of Category entities to a list of CategoryDTOs.
     * This method does not include subcategories by default.
     *
     * @param categories The list of Category entities to convert
     * @return A list of CategoryDTOs
     */
    public List<CategoryDTO> toDTOList(List<Category> categories) {
        if (categories == null) {
            return Collections.emptyList();
        }
        
        return categories.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts a CategoryDTO to a Category entity.
     * This method creates a new Category entity but does not handle parent-child relationships.
     * Those should be managed separately to avoid circular dependencies.
     *
     * @param categoryDTO The CategoryDTO to convert
     * @return A new Category entity populated with data from the DTO
     */
    public Category toEntity(CategoryDTO categoryDTO) {
        if (categoryDTO == null) {
            return null;
        }

        Category category = new Category();
        updateEntityFromDTO(categoryDTO, category);
        
        return category;
    }

    /**
     * Updates a Category entity with values from a CategoryDTO.
     * Does not update relationships to avoid circular dependencies.
     *
     * @param categoryDTO The source CategoryDTO
     * @param category The target Category entity to update
     */
    public void updateEntityFromDTO(CategoryDTO categoryDTO, Category category) {
        if (categoryDTO == null || category == null) {
            return;
        }

        // Update simple properties
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setSlug(categoryDTO.getSlug());
        category.setActive(categoryDTO.isActive());
        
        // FIXME: Handle parent category relationship properly to avoid circular dependencies
        // The parent-child relationships should be managed at the service layer
        
        // TODO: Add validation for required fields (e.g., name, slug)
        // TODO: Consider adding slug generation/normalization logic if needed
    }
}