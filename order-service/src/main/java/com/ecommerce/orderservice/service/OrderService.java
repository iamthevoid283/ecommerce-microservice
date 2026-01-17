package com.ecommerce.orderservice.service;

import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.orderservice.client.ProductServiceClient;
import com.ecommerce.orderservice.client.UserServiceClient;
import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import com.ecommerce.orderservice.entity.OrderStatus;
import com.ecommerce.orderservice.messaging.OrderEventPublisher;
import com.ecommerce.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for order operations with inter-service communication
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

        private final OrderRepository orderRepository;
        private final UserServiceClient userServiceClient;
        private final ProductServiceClient productServiceClient;
        private final OrderEventPublisher orderEventPublisher;

        /**
         * Create a new order
         * This method demonstrates SYNCHRONOUS inter-service communication:
         * 1. Validate user via User Service
         * 2. Check and reserve stock via Product Service
         * 3. Create order
         */
        @Transactional
        public OrderDTO createOrder(CreateOrderRequest request) {
                log.info("Creating order for user: {}", request.getUserId());

                // Step 1: Validate user (SYNCHRONOUS call to User Service)
                log.info("Step 1: Validating user {}", request.getUserId());
                UserValidationResponse userValidation = userServiceClient.validateUser(request.getUserId());

                if (!userValidation.isValid()) {
                        throw new IllegalArgumentException("User validation failed: " + userValidation.getMessage());
                }
                log.info("User validation successful");

                // Step 2: Validate products and check stock (SYNCHRONOUS calls to Product
                // Service)
                log.info("Step 2: Validating products and checking stock");
                for (OrderItemRequest itemRequest : request.getItems()) {
                        StockCheckResponse stockCheck = productServiceClient.checkStock(
                                        itemRequest.getProductId(),
                                        itemRequest.getQuantity());

                        if (!stockCheck.isAvailable()) {
                                throw new IllegalStateException(
                                                "Product " + itemRequest.getProductId() + ": "
                                                                + stockCheck.getMessage());
                        }
                }
                log.info("All products available");

                // Step 3: Create order entity
                log.info("Step 3: Creating order entity");
                Order order = Order.builder()
                                .userId(request.getUserId())
                                .status(OrderStatus.PENDING)
                                .build();

                // Step 4: Add order items and reserve stock
                log.info("Step 4: Adding items and reserving stock");
                for (OrderItemRequest itemRequest : request.getItems()) {
                        // Get product details
                        ProductDTO product = productServiceClient.getProduct(itemRequest.getProductId());

                        // Reserve stock (SYNCHRONOUS call to Product Service)
                        ReserveStockRequest reserveRequest = ReserveStockRequest.builder()
                                        .quantity(itemRequest.getQuantity())
                                        .orderId("TEMP-" + System.currentTimeMillis()) // Will be updated after order is
                                                                                       // saved
                                        .build();

                        productServiceClient.reserveStock(itemRequest.getProductId(), reserveRequest);
                        log.info("Reserved {} units of product {}", itemRequest.getQuantity(), product.getName());

                        // Create order item
                        OrderItem orderItem = OrderItem.builder()
                                        .productId(product.getId())
                                        .productName(product.getName())
                                        .price(product.getPrice())
                                        .quantity(itemRequest.getQuantity())
                                        .build();

                        orderItem.calculateSubtotal();
                        order.addItem(orderItem);
                }

                // Step 5: Calculate total and save order
                log.info("Step 5: Calculating total and saving order");
                order.calculateTotalAmount();
                Order savedOrder = orderRepository.save(order);

                log.info("Order created successfully with ID: {}", savedOrder.getId());

                // TODO: Publish OrderCreatedEvent (ASYNCHRONOUS - will be implemented in Phase
                // 2)

                return mapToDTO(savedOrder);
        }

        /**
         * Get order by ID
         */
        @Transactional(readOnly = true)
        public OrderDTO getOrderById(Long id) {
                log.info("Fetching order with ID: {}", id);

                Order order = orderRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Order", id.toString()));

                return mapToDTO(order);
        }

        /**
         * Get all orders for a user
         */
        @Transactional(readOnly = true)
        public List<OrderDTO> getOrdersByUserId(Long userId) {
                log.info("Fetching orders for user: {}", userId);

                return orderRepository.findByUserId(userId).stream()
                                .map(this::mapToDTO)
                                .collect(Collectors.toList());
        }

        /**
         * Update order status
         */
        @Transactional
        public OrderDTO updateOrderStatus(Long orderId, OrderStatus newStatus) {
                log.info("Updating order {} status to {}", orderId, newStatus);

                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId.toString()));

                order.setStatus(newStatus);
                Order updatedOrder = orderRepository.save(order);

                log.info("Order status updated successfully");

                return mapToDTO(updatedOrder);
        }

        /**
         * Map Order entity to OrderDTO
         */
        private OrderDTO mapToDTO(Order order) {
                List<OrderItemDTO> itemDTOs = order.getItems().stream()
                                .map(item -> OrderItemDTO.builder()
                                                .id(item.getId())
                                                .productId(item.getProductId())
                                                .productName(item.getProductName())
                                                .price(item.getPrice())
                                                .quantity(item.getQuantity())
                                                .subtotal(item.getSubtotal())
                                                .build())
                                .collect(Collectors.toList());

                return OrderDTO.builder()
                                .id(order.getId())
                                .userId(order.getUserId())
                                .status(order.getStatus())
                                .totalAmount(order.getTotalAmount())
                                .items(itemDTOs)
                                .createdAt(order.getCreatedAt())
                                .updatedAt(order.getUpdatedAt())
                                .build();
        }
}
