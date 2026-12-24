package com.example.userservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "merchant_profiles")
@Getter
@Setter
public class MerchantProfileJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String keycloakId;

    private String taxCode;

    private String bankName;

    private String bankAccountNumber;

    private String bankAccountHolder;

    @Column(nullable = false)
    private String approvalStatus = "PENDING";

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
