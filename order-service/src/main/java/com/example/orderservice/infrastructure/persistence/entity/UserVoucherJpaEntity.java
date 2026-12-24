package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "user_vouchers",
        uniqueConstraints = @UniqueConstraint(columnNames = {"voucher_id", "user_keycloak_id"})
)
@Getter
@Setter
public class UserVoucherJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    private VoucherJpaEntity voucher;

    @Column(name = "user_keycloak_id", nullable = false)
    private String userKeycloakId;

    // CLAIMED | AUTO_GRANT
    @Column(nullable = false)
    private String source;

    // AVAILABLE | RESERVED | USED | EXPIRED
    @Column(nullable = false)
    private String status = "AVAILABLE";

    @Column(nullable = false)
    private Instant savedAt;

    @Column(nullable = false)
    private Instant userStartAt;

    @Column(nullable = false)
    private Instant userEndAt;

    @Column(nullable = false)
    private Integer usedCount = 0;

    private Instant lastUsedAt;
}
