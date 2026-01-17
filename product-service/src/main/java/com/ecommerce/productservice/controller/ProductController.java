package com.ecommerce.productservice.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.security.SecurityConstants;
import com.ecommerce.productservice.dto.*;
import com.ecommerce.productservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for product operations
 * 
 * Authentication is handled by API Gateway.
 * This controller uses headers to check authorization.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * Create a new product
     * Only ADMIN and SELLER can create products
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductDTO> createProduct(
            @RequestHeader(value = SecurityConstants.HEADER_USER_ROLE, required = false) String role,
            @RequestHeader(value = SecurityConstants.HEADER_USER_ID, required = false) Long userId,
            @Valid @RequestBody CreateProductRequest request) {

        log.info("REST request to create product: {} by user {} with role {}", request.getName(), userId, role);

        // Authorization check - only ADMIN/SELLER can create products
        validateProductManagementAccess(role);

        ProductDTO product = productService.createProduct(request);
        return ApiResponse.success("Product created successfully", product);
    }

    /**
     * Get product by ID - PUBLIC
     */
    @GetMapping("/{id}")
    public ApiResponse<ProductDTO> getProductById(@PathVariable Long id) {
        log.info("REST request to get product: {}", id);
        ProductDTO product = productService.getProductById(id);
        return ApiResponse.success(product);
    }

    /**
     * Get all products - PUBLIC
     */
    @GetMapping
    public ApiResponse<List<ProductDTO>> getAllProducts() {
        log.info("REST request to get all products");
        List<ProductDTO> products = productService.getAllProducts();
        return ApiResponse.success(products);
    }

    /**
     * Check stock availability - used by other services
     */
    @GetMapping("/{id}/check-stock")
    public ApiResponse<StockCheckResponse> checkStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        log.info("REST request to check stock for product {} with quantity {}", id, quantity);
        StockCheckResponse response = productService.checkStock(id, quantity);
        return ApiResponse.success(response);
    }

    /**
     * Reserve stock - used by Order Service (internal call)
     */
    @PostMapping("/{id}/reserve-stock")
    public ApiResponse<ProductDTO> reserveStock(
            @PathVariable Long id,
            @Valid @RequestBody ReserveStockRequest request) {
        log.info("REST request to reserve stock for product {}", id);
        ProductDTO product = productService.reserveStock(id, request);
        return ApiResponse.success("Stock reserved successfully", product);
    }

    /**
     * Release reserved stock - used when order is cancelled
     */
    @PostMapping("/{id}/release-stock")
    public ApiResponse<ProductDTO> releaseStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        log.info("REST request to release stock for product {}", id);
        ProductDTO product = productService.releaseStock(id, quantity);
        return ApiResponse.success("Stock released successfully", product);
    }

    /**
     * Validate that user has permission to manage products
     */
    private void validateProductManagementAccess(String role) {
        if (role == null ||
                (!role.equals(SecurityConstants.ROLE_ADMIN) && !role.equals(SecurityConstants.ROLE_SELLER))) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only ADMIN or SELLER can manage products");
        }
    }
}
