package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "voucher_usages",
        uniqueConstraints = @UniqueConstraint(columnNames = {"voucher_id", "order_id"})
)
@Getter
@Setter
public class VoucherUsageJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    private VoucherJpaEntity voucher;

    // NULL nếu là voucher CHECKOUT_VISIBLE dùng trực tiếp không qua ví
    private Long userVoucherId;

    @Column(nullable = false)
    private String userKeycloakId;

    // ID đơn hàng (chỉ lưu ID, không tạo FK sang orders để dễ tách voucher-service sau này)
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount;

    // RESERVED | CONFIRMED | RELEASED
    @Column(nullable = false)
    private String status = "RESERVED";

    @Column(nullable = false)
    private Instant reservedAt;

    private Instant expiresAt;

    private Instant confirmedAt;

    private Instant releasedAt;
}
