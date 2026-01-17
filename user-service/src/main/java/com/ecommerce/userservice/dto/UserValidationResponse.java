package com.ecommerce.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for user validation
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

    public static UserValidationResponse valid(Long userId) {
        return UserValidationResponse.builder()
                .userId(userId)
                .valid(true)
                .active(true)
                .message("User is valid and active")
                .build();
    }

    public static UserValidationResponse invalid(String message) {
        return UserValidationResponse.builder()
                .valid(false)
                .active(false)
                .message(message)
                .build();
    }
}
