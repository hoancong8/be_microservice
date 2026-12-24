package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_vouchers")
@Getter
@Setter
public class OrderVoucherJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderJpaEntity order;

    // ID tham chiếu sang bảng vouchers (không FK để dễ tách voucher-service sau này)
    @Column(nullable = false)
    private Long voucherId;

    @Column(nullable = false)
    private String voucherCodeSnapshot;

    // ADMIN | SHOP | SHIPPING
    @Column(nullable = false)
    private String voucherGroup;

    // ID cửa hàng nếu là SHOP voucher
    private Long storeId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount;
}
