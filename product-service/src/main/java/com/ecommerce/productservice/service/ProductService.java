package com.ecommerce.productservice.service;

import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.productservice.dto.*;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for product operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Create a new product
     */
    @Transactional
    public ProductDTO createProduct(CreateProductRequest request) {
        log.info("Creating product: {}", request.getName());

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .reservedStock(0)
                .category(request.getCategory())
                .active(true)
                .build();

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return mapToDTO(savedProduct);
    }

    /**
     * Get product by ID
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id.toString()));

        return mapToDTO(product);
    }

    /**
     * Get all active products
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        log.info("Fetching all active products");

        return productRepository.findByActiveTrue().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Check if stock is available
     */
    @Transactional(readOnly = true)
    public StockCheckResponse checkStock(Long productId, Integer quantity) {
        log.info("Checking stock for product {} with quantity {}", productId, quantity);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId.toString()));

        if (product.hasAvailableStock(quantity)) {
            return StockCheckResponse.available(productId, quantity, product.getAvailableStock());
        } else {
            return StockCheckResponse.unavailable(productId, quantity, product.getAvailableStock());
        }
    }

    /**
     * Reserve stock for an order
     */
    @Transactional
    public ProductDTO reserveStock(Long productId, ReserveStockRequest request) {
        log.info("Reserving {} units of product {} for order {}",
                request.getQuantity(), productId, request.getOrderId());

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId.toString()));

        product.reserveStock(request.getQuantity());
        Product updatedProduct = productRepository.save(product);

        log.info("Stock reserved successfully. Available stock: {}", updatedProduct.getAvailableStock());

        return mapToDTO(updatedProduct);
    }

    /**
     * Release reserved stock (e.g., when order is cancelled)
     */
    @Transactional
    public ProductDTO releaseStock(Long productId, Integer quantity) {
        log.info("Releasing {} units of reserved stock for product {}", quantity, productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId.toString()));

        product.releaseStock(quantity);
        Product updatedProduct = productRepository.save(product);

        log.info("Reserved stock released successfully");

        return mapToDTO(updatedProduct);
    }

    /**
     * Map Product entity to ProductDTO
     */
    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .reservedStock(product.getReservedStock())
                .availableStock(product.getAvailableStock())
                .category(product.getCategory())
                .active(product.getActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
