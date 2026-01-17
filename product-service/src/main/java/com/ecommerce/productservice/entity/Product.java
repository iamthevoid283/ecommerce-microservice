package com.ecommerce.productservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer stock;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer reservedStock = 0;
    
    @Column(length = 100)
    private String category;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Get available stock (total stock - reserved stock)
     */
    public Integer getAvailableStock() {
        return stock - reservedStock;
    }
    
    /**
     * Check if product has enough available stock
     */
    public boolean hasAvailableStock(Integer quantity) {
        return getAvailableStock() >= quantity;
    }
    
    /**
     * Reserve stock for an order
     */
    public void reserveStock(Integer quantity) {
        if (!hasAvailableStock(quantity)) {
            throw new IllegalStateException("Insufficient stock available");
        }
        this.reservedStock += quantity;
    }
    
    /**
     * Release reserved stock (e.g., when order is cancelled)
     */
    public void releaseStock(Integer quantity) {
        if (this.reservedStock < quantity) {
            throw new IllegalStateException("Cannot release more stock than reserved");
        }
        this.reservedStock -= quantity;
    }
    
    /**
     * Confirm stock reservation (reduce actual stock)
     */
    public void confirmStockReservation(Integer quantity) {
        if (this.reservedStock < quantity) {
            throw new IllegalStateException("Cannot confirm more stock than reserved");
        }
        this.stock -= quantity;
        this.reservedStock -= quantity;
    }
}
