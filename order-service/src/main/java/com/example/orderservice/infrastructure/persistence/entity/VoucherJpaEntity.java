package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "vouchers")
@Getter
@Setter
public class VoucherJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private VoucherCampaignJpaEntity campaign;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String title;

    // Nhóm voucher khi ghép trên 1 đơn: ADMIN | SHOP | SHIPPING
    @Column(nullable = false)
    private String voucherGroup;

    // Hình thức phân phối: CLAIMABLE (cần lưu) | AUTO_GRANT (tự cấp) | CHECKOUT_VISIBLE (hiện lúc thanh toán)
    @Column(nullable = false)
    private String distributionType;

    // Bên phát hành: ADMIN | SHOP
    @Column(nullable = false)
    private String issuerType;

    // ID cửa hàng bên catalog_db (bắt buộc nếu SHOP voucher; NULL nếu toàn sàn)
    private Long storeId;

    @Column(nullable = false)
    private String createdByKeycloakId;

    // true nếu chỉ định cho danh sách tài khoản cụ thể (voucher_targets)
    @Column(nullable = false)
    private boolean isPersonalized = false;

    // PERCENT | FIXED
    @Column(nullable = false)
    private String discountType;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal discountValue;

    // Trần giảm tối đa khi discountType = PERCENT
    @Column(precision = 15, scale = 2)
    private BigDecimal maxDiscountAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal minOrderAmount = BigDecimal.ZERO;

    // Tổng lượt sử dụng thành công tối đa trên toàn hệ thống
    @Column(nullable = false)
    private Integer maxUsage;

    @Column(nullable = false)
    private Integer usedCount = 0;

    // Số lượt đang giữ tạm thời khi checkout (tránh vượt maxUsage khi đồng thời)
    @Column(nullable = false)
    private Integer reservedCount = 0;

    // Tổng lượt cho phép lưu/nhận tối đa (NULL nếu không giới hạn lượt lưu)
    private Integer maxClaims;

    @Column(nullable = false)
    private Integer claimedCount = 0;

    @Column(nullable = false)
    private Integer usageLimitPerUser = 1;

    @Column(nullable = false)
    private Integer claimLimitPerUser = 1;

    // Cách tính hạn trong ví: FIXED_END_AT | DAYS_AFTER_CLAIM
    @Column(nullable = false)
    private String expiryType = "FIXED_END_AT";

    // Số ngày hiệu lực tính từ lúc lưu (dùng khi expiryType = DAYS_AFTER_CLAIM)
    private Integer validDaysAfterClaim;

    @Column(nullable = false)
    private Instant startAt;

    @Column(nullable = false)
    private Instant endAt;

    @Column(nullable = false)
    private boolean isActive = true;

    @Version
    private Long version;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
