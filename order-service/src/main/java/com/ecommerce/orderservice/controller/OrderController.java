package com.ecommerce.orderservice.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.security.SecurityConstants;
import com.ecommerce.orderservice.dto.CreateOrderRequest;
import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.entity.OrderStatus;
import com.ecommerce.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for order operations
 * 
 * Authentication is handled by API Gateway.
 * This controller uses headers for user context and authorization.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order
     * Users can only create orders for themselves
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderDTO> createOrder(
            @RequestHeader(SecurityConstants.HEADER_USER_ID) Long authenticatedUserId,
            @RequestHeader(SecurityConstants.HEADER_USER_ROLE) String role,
            @Valid @RequestBody CreateOrderRequest request) {

        log.info("REST request to create order for user: {} by authenticated user: {}",
                request.getUserId(), authenticatedUserId);

        // Authorization: Users can only create orders for themselves (unless ADMIN)
        if (!request.getUserId().equals(authenticatedUserId) &&
                !role.equals(SecurityConstants.ROLE_ADMIN)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only create orders for yourself");
        }

        OrderDTO order = orderService.createOrder(request);
        return ApiResponse.success("Order created successfully", order);
    }

    /**
     * Get order by ID
     * Users can only view their own orders (unless ADMIN)
     */
    @GetMapping("/{id}")
    public ApiResponse<OrderDTO> getOrderById(
            @RequestHeader(SecurityConstants.HEADER_USER_ID) Long authenticatedUserId,
            @RequestHeader(SecurityConstants.HEADER_USER_ROLE) String role,
            @PathVariable Long id) {

        log.info("REST request to get order: {} by user: {}", id, authenticatedUserId);

        OrderDTO order = orderService.getOrderById(id);

        // Authorization: Users can only view their own orders (unless ADMIN)
        if (!order.getUserId().equals(authenticatedUserId) &&
                !role.equals(SecurityConstants.ROLE_ADMIN)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only view your own orders");
        }

        return ApiResponse.success(order);
    }

    /**
     * Get all orders for a user
     * Users can only view their own orders (unless ADMIN)
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<List<OrderDTO>> getOrdersByUserId(
            @RequestHeader(SecurityConstants.HEADER_USER_ID) Long authenticatedUserId,
            @RequestHeader(SecurityConstants.HEADER_USER_ROLE) String role,
            @PathVariable Long userId) {

        log.info("REST request to get orders for user: {} by authenticated user: {}",
                userId, authenticatedUserId);

        // Authorization: Users can only view their own orders (unless ADMIN)
        if (!userId.equals(authenticatedUserId) &&
                !role.equals(SecurityConstants.ROLE_ADMIN)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only view your own orders");
        }

        List<OrderDTO> orders = orderService.getOrdersByUserId(userId);
        return ApiResponse.success(orders);
    }

    /**
     * Update order status
     * Only ADMIN can update order status
     */
    @PatchMapping("/{id}/status")
    public ApiResponse<OrderDTO> updateOrderStatus(
            @RequestHeader(SecurityConstants.HEADER_USER_ROLE) String role,
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        log.info("REST request to update order {} status to {}", id, status);

        // Authorization: Only ADMIN can update order status
        if (!role.equals(SecurityConstants.ROLE_ADMIN)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only ADMIN can update order status");
        }

        OrderDTO order = orderService.updateOrderStatus(id, status);
        return ApiResponse.success("Order status updated", order);
    }
}
