package com.example.deliveryservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
public class DeliveryJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String trackingCode;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false)
    private Long storeId;

    @Column(nullable = false)
    private String customerKeycloakId;

    private String shipperKeycloakId;

    @Column(nullable = false, length = 30)
    @ColumnDefault("'STANDARD'")
    private String shippingType = "STANDARD";

    @Column(columnDefinition = "text", nullable = false)
    private String pickupAddress;

    private Double pickupLat;

    private Double pickupLng;

    @Column(columnDefinition = "text", nullable = false)
    private String dropoffAddress;

    private Double dropoffLat;

    private Double dropoffLng;

    private String otpCode;

    @Column(columnDefinition = "text")
    private String packingProofUrl;

    @Column(nullable = false)
    private String status = "WAITING_SHIPPER";

    private Instant assignedAt;

    private Instant deliveredAt;
}
