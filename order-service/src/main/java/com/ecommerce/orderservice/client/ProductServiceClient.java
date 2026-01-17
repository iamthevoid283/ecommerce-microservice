package com.ecommerce.orderservice.client;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.exception.ServiceCommunicationException;
import com.ecommerce.orderservice.dto.ProductDTO;
import com.ecommerce.orderservice.dto.ReserveStockRequest;
import com.ecommerce.orderservice.dto.StockCheckResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Client for communicating with Product Service
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProductServiceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.product-service.url:http://localhost:8082}")
    private String productServiceUrl;

    /**
     * Check stock availability
     */
    public StockCheckResponse checkStock(Long productId, Integer quantity) {
        log.info("Calling Product Service to check stock for product {} with quantity {}",
                productId, quantity);

        try {
            WebClient webClient = webClientBuilder.baseUrl(productServiceUrl).build();

            ApiResponse<StockCheckResponse> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/products/{id}/check-stock")
                            .queryParam("quantity", quantity)
                            .build(productId))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<StockCheckResponse>>() {
                    })
                    .block();

            if (response == null || response.getData() == null) {
                throw new ServiceCommunicationException("Product Service", "Empty response received");
            }

            log.info("Stock check response: {}", response.getData());
            return response.getData();

        } catch (Exception e) {
            log.error("Error calling Product Service for product {}: {}", productId, e.getMessage());
            throw new ServiceCommunicationException("Product Service",
                    "Failed to check stock: " + e.getMessage(), e);
        }
    }

    /**
     * Reserve stock for an order
     */
    public ProductDTO reserveStock(Long productId, ReserveStockRequest request) {
        log.info("Calling Product Service to reserve {} units of product {}",
                request.getQuantity(), productId);

        try {
            WebClient webClient = webClientBuilder.baseUrl(productServiceUrl).build();

            ApiResponse<ProductDTO> response = webClient.post()
                    .uri("/api/products/{id}/reserve-stock", productId)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<ProductDTO>>() {
                    })
                    .block();

            if (response == null || response.getData() == null) {
                throw new ServiceCommunicationException("Product Service", "Empty response received");
            }

            log.info("Stock reserved successfully for product {}", productId);
            return response.getData();

        } catch (Exception e) {
            log.error("Error reserving stock for product {}: {}", productId, e.getMessage());
            throw new ServiceCommunicationException("Product Service",
                    "Failed to reserve stock: " + e.getMessage(), e);
        }
    }

    /**
     * Get product details
     */
    public ProductDTO getProduct(Long productId) {
        log.info("Calling Product Service to get product {}", productId);

        try {
            WebClient webClient = webClientBuilder.baseUrl(productServiceUrl).build();

            ApiResponse<ProductDTO> response = webClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<ProductDTO>>() {
                    })
                    .block();

            if (response == null || response.getData() == null) {
                throw new ServiceCommunicationException("Product Service", "Empty response received");
            }

            return response.getData();

        } catch (Exception e) {
            log.error("Error getting product {}: {}", productId, e.getMessage());
            throw new ServiceCommunicationException("Product Service",
                    "Failed to get product: " + e.getMessage(), e);
        }
    }
}
