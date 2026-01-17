package com.ecommerce.orderservice.client;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.exception.ServiceCommunicationException;
import com.ecommerce.orderservice.dto.UserValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Client for communicating with User Service
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UserServiceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.user-service.url:http://localhost:8081}")
    private String userServiceUrl;

    /**
     * Validate user by ID
     */
    public UserValidationResponse validateUser(Long userId) {
        log.info("Calling User Service to validate user: {}", userId);

        try {
            WebClient webClient = webClientBuilder.baseUrl(userServiceUrl).build();

            ApiResponse<UserValidationResponse> response = webClient.get()
                    .uri("/api/users/validate/{id}", userId)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<UserValidationResponse>>() {
                    })
                    .block();

            if (response == null || response.getData() == null) {
                throw new ServiceCommunicationException("User Service", "Empty response received");
            }

            log.info("User validation response: {}", response.getData());
            return response.getData();

        } catch (Exception e) {
            log.error("Error calling User Service for user {}: {}", userId, e.getMessage());
            throw new ServiceCommunicationException("User Service",
                    "Failed to validate user: " + e.getMessage(), e);
        }
    }

    /**
     * Fallback method when user service is unavailable
     */
    public UserValidationResponse validateUserFallback(Long userId, Throwable t) {
        log.warn("Using fallback for user validation. User: {}, Error: {}", userId, t.getMessage());
        return UserValidationResponse.invalid("User service is temporarily unavailable");
    }
}
