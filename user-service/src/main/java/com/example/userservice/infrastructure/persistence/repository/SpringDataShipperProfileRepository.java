package com.example.userservice.infrastructure.persistence.repository;

import com.example.userservice.infrastructure.persistence.entity.ShipperProfileJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataShipperProfileRepository extends JpaRepository<ShipperProfileJpaEntity, Long> {
    Optional<ShipperProfileJpaEntity> findByKeycloakId(String keycloakId);
    List<ShipperProfileJpaEntity> findByApprovalStatus(String approvalStatus);
}
