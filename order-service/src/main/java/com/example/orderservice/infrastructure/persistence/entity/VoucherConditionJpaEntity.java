package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "voucher_conditions")
@Getter
@Setter
public class VoucherConditionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    private VoucherJpaEntity voucher;

    // CATEGORY_ID | PRODUCT_ID | STORE_ID | USER_TIER | PAYMENT_METHOD | NEW_USER_ONLY
    @Column(nullable = false)
    private String conditionType;

    // IN | NOT_IN | EQ | GTE
    @Column(nullable = false)
    private String operator = "IN";

    // Giá trị tham chiếu (vd "1,2,5" cho category_id/product_id bên catalog_db, hoặc "VIP", "VNPAY")
    @Column(columnDefinition = "text", nullable = false)
    private String conditionValue;
}
