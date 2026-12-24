package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class OrderJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String orderCode;

    @Column(nullable = false)
    private String keycloakId;

    // ID cửa hàng bên catalog_db (không tạo khóa ngoại chéo DB)
    private Long storeId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer quantity;

    private String shippingAddress;

    private String shippingPhone;

    private Double shippingLat;

    private Double shippingLng;

    @Column(precision = 15, scale = 2)
    private BigDecimal subtotalAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal discountAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal shippingFee;

    @Column(precision = 15, scale = 2)
    private BigDecimal totalAmount;

    private String appliedVoucherCode;

    @Column(nullable = false)
    private String status = "PENDING";

    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
        if (this.orderCode == null) {
            this.orderCode = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
}
