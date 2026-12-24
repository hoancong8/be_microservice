package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "voucher_campaigns")
@Getter
@Setter
public class VoucherCampaignJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    // ADMIN | SHOP
    @Column(nullable = false)
    private String issuerType;

    // ID cửa hàng bên catalog_db (NULL nếu là chiến dịch của Admin)
    private Long storeId;

    @Column(nullable = false)
    private String createdByKeycloakId;

    @Column(nullable = false)
    private Instant startAt;

    @Column(nullable = false)
    private Instant endAt;

    // DRAFT | ACTIVE | PAUSED | ENDED
    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
