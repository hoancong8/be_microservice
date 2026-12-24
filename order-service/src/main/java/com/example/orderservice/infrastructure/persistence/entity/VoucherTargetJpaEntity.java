package com.example.orderservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "voucher_targets",
        uniqueConstraints = @UniqueConstraint(columnNames = {"voucher_id", "user_keycloak_id"})
)
@Getter
@Setter
public class VoucherTargetJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false)
    private VoucherJpaEntity voucher;

    @Column(name = "user_keycloak_id", nullable = false)
    private String userKeycloakId;

    private String grantedByRule;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
