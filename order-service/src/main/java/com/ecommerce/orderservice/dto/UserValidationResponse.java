package com.ecommerce.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user validation response from User Service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserValidationResponse {
    private Long userId;
    private boolean valid;
    private boolean active;
    private String message;

    public static UserValidationResponse invalid(String message) {
        return UserValidationResponse.builder()
                .valid(false)
                .active(false)
                .message(message)
                .build();
    }
}
