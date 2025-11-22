package com.group.four.aimsbackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String barcode;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_new")
    private Boolean isNew;

    @Column(name = "primary_color")
    private String primaryColor;

    @Column(name = "return_condition")
    private String returnCondition;

    // Physical attributes
    @Column(nullable = false)
    private Double height; // cm

    @Column(nullable = false)
    private Double width; // cm

    @Column(nullable = false)
    private Double length; // cm

    @Column(nullable = false)
    private Double weight; // kg

    // Pricing
    @Column(name = "original_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal originalValue;

    @Column(name = "current_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentPrice;

    // Stock management
    @Column(nullable = false)
    private Integer quantity = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status = ProductStatus.ACTIVE;

    // Audit fields
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Business logic methods
    public boolean canDelete() {
        return quantity == 0;
    }

    public boolean isPriceValid() {
        if (originalValue == null || currentPrice == null) {
            return false;
        }
        BigDecimal minPrice = originalValue.multiply(BigDecimal.valueOf(0.30));
        BigDecimal maxPrice = originalValue.multiply(BigDecimal.valueOf(1.50));
        return currentPrice.compareTo(minPrice) >= 0 && currentPrice.compareTo(maxPrice) <= 0;
    }

    public void deactivate() {
        this.status = ProductStatus.DEACTIVATED;
    }

    public void activate() {
        this.status = ProductStatus.ACTIVE;
    }

    public void updateQuantity(Integer soldQuantity) {
        this.quantity -= soldQuantity;
        if (this.quantity < 0) {
            this.quantity = 0;
        }
    }

    public void adjustQuantity(Integer adjustmentQuantity, String reason) {
        this.quantity += adjustmentQuantity;
        if (this.quantity < 0) {
            this.quantity = 0;
        }
    }
}
