package com.ecommerce.orderservice.entity;

public enum OrderStatus {
    PENDING, // Order created, waiting for payment
    CONFIRMED, // Payment confirmed
    PROCESSING, // Order is being processed
    SHIPPED, // Order has been shipped
    DELIVERED, // Order delivered to customer
    CANCELLED // Order cancelled
}
