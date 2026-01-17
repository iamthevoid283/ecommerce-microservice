package com.ecommerce.productservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for stock check
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockCheckResponse {

    private Long productId;
    private Integer requestedQuantity;
    private Integer availableStock;
    private boolean available;
    private String message;

    public static StockCheckResponse available(Long productId, Integer requestedQuantity, Integer availableStock) {
        return StockCheckResponse.builder()
                .productId(productId)
                .requestedQuantity(requestedQuantity)
                .availableStock(availableStock)
                .available(true)
                .message("Stock is available")
                .build();
    }

    public static StockCheckResponse unavailable(Long productId, Integer requestedQuantity, Integer availableStock) {
        return StockCheckResponse.builder()
                .productId(productId)
                .requestedQuantity(requestedQuantity)
                .availableStock(availableStock)
                .available(false)
                .message(String.format("Insufficient stock. Requested: %d, Available: %d",
                        requestedQuantity, availableStock))
                .build();
    }
}
