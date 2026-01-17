package com.ecommerce.userservice.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.userservice.dto.CreateUserRequest;
import com.ecommerce.userservice.dto.UserDTO;
import com.ecommerce.userservice.dto.UserValidationResponse;
import com.ecommerce.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user operations
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("User Service is running");
    }

    /**
     * Create a new user
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("REST request to create user: {}", request.getEmail());
        UserDTO user = userService.createUser(request);
        return ApiResponse.success("User created successfully", user);
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ApiResponse<UserDTO> getUserById(@PathVariable Long id) {
        log.info("REST request to get user: {}", id);
        UserDTO user = userService.getUserById(id);
        return ApiResponse.success(user);
    }

    /**
     * Validate user - used by other services
     */
    @GetMapping("/validate/{id}")
    public ApiResponse<UserValidationResponse> validateUser(@PathVariable Long id) {
        log.info("REST request to validate user: {}", id);
        UserValidationResponse validation = userService.validateUser(id);
        return ApiResponse.success(validation);
    }
}
