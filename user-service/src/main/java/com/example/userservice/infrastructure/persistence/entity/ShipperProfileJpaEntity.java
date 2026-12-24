package com.example.userservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "shipper_profiles")
@Getter
@Setter
public class ShipperProfileJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String keycloakId;

    @Column(nullable = false)
    private String vehicleType;

    @Column(nullable = false)
    private String licensePlate;

    @Column(nullable = false)
    private boolean isOnline = false;

    @Column(nullable = false)
    private String approvalStatus = "PENDING";

    @Column(nullable = false)
    private Double ratingAvg = 5.0;
}
