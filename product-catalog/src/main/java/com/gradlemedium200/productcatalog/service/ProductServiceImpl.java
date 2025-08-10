package com.gradlemedium200.productcatalog.service;

import com.gradlemedium200.productcatalog.dto.ProductDTO;
import com.gradlemedium200.productcatalog.model.Product;
import com.gradlemedium200.productcatalog.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of the ProductService interface.
 * Provides the business logic for product operations.
 */
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        // In a real implementation, we would fetch from the repository and map to DTOs
        // For now, return a mock list
        return createMockProducts();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDTO> getProductById(Long id) {
        // In a real implementation, we would fetch from the repository and map to DTO
        // For now, return a mock product
        if (id != null && id > 0) {
            return Optional.of(createMockProduct(id));
        }
        return Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductEntityById(Long id) {
        // In a real implementation, we would fetch from the repository
        // For now, create a mock entity
        Product product = new Product();
        product.setId(id);
        product.setName("Mock Product " + id);
        product.setDescription("Description for mock product " + id);
        product.setSku("SKU-" + id);
        product.setPrice(BigDecimal.valueOf(100 + id));
        product.setActive(true);
        
        return product;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDTO> getProductBySku(String sku) {
        // In a real implementation, we would fetch from the repository and map to DTO
        // For now, return a mock product
        if (sku != null && !sku.isEmpty()) {
            // Extract the ID from the mock SKU format "SKU-123"
            try {
                Long id = Long.parseLong(sku.replace("SKU-", ""));
                return Optional.of(createMockProduct(id));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    @Override
    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        // In a real implementation, we would validate, map to entity, save, and map back to DTO
        // For now, just return a mock product with a generated ID
        Long newId = new Random().nextLong() & Long.MAX_VALUE; // Ensure positive ID
        return createMockProduct(newId);
    }
    
    @Override
    @Transactional
    public Object createProduct(Object productData) {
        // In a real implementation, we would convert the object to ProductDTO
        // For now, just return a mock product with a generated ID
        Long newId = new Random().nextLong() & Long.MAX_VALUE; // Ensure positive ID
        return createMockProduct(newId);
    }

    @Override
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        // In a real implementation, we would validate, find the entity, update, save, and map to DTO
        // For now, just return the updated mock product
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        return createMockProduct(id);
    }
    
    @Override
    @Transactional
    public Object updateProduct(Long id, Object productData) {
        // In a real implementation, we would convert the object to ProductDTO
        // For now, just return the updated mock product
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        return createMockProduct(id);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        // In a real implementation, we would find and delete the entity
        // For now, just validate the ID
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // No further action needed for mock implementation
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        // In a real implementation, we would fetch from the repository based on category and map to DTOs
        // For now, return a filtered mock list
        return createMockProducts().stream()
                .filter(product -> product.getCategoryId() != null && product.getCategoryId().equals(categoryId))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByName(String name) {
        // In a real implementation, we would fetch from the repository based on name and map to DTOs
        // For now, return a filtered mock list
        if (name == null || name.isEmpty()) {
            return Collections.emptyList();
        }
        
        return createMockProducts().stream()
                .filter(product -> product.getName() != null && product.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getActiveProducts() {
        // In a real implementation, we would fetch active products from the repository and map to DTOs
        // For now, return a filtered mock list
        return createMockProducts().stream()
                .filter(ProductDTO::isActive)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getTopSellingProducts(int limit) {
        // In a real implementation, we would fetch top selling products from the repository and map to DTOs
        // For now, return a limited mock list
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }
        
        return createMockProducts().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getNewArrivals(int limit) {
        // In a real implementation, we would fetch new arrivals from the repository and map to DTOs
        // For now, return a limited mock list
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }
        
        return createMockProducts().stream()
                .sorted(Comparator.comparing(ProductDTO::getId).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper method to create a mock product
     * 
     * @param id Product ID
     * @return Mock ProductDTO
     */
    private ProductDTO createMockProduct(Long id) {
        ProductDTO product = new ProductDTO();
        product.setId(id);
        product.setName("Product " + id);
        product.setDescription("Description for product " + id);
        product.setSku("SKU-" + id);
        product.setPrice(BigDecimal.valueOf(100 + id));
        product.setImageUrl("https://example.com/images/product-" + id + ".jpg");
        product.setCategoryId(id % 5 + 1); // 5 mock categories
        product.setActive(true);
        return product;
    }
    
    /**
     * Helper method to create a list of mock products
     * 
     * @return List of mock ProductDTOs
     */
    private List<ProductDTO> createMockProducts() {
        List<ProductDTO> products = new ArrayList<>();
        for (long i = 1; i <= 10; i++) {
            products.add(createMockProduct(i));
        }
        return products;
    }
}