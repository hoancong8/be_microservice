package com.example.deliveryservice.infrastructure.persistence.repository;

import com.example.deliveryservice.infrastructure.persistence.entity.DeliveryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataDeliveryRepository extends JpaRepository<DeliveryJpaEntity, Long> {
    Optional<DeliveryJpaEntity> findByOrderId(Long orderId);
    List<DeliveryJpaEntity> findByStatus(String status);
    List<DeliveryJpaEntity> findByStoreIdOrderByIdDesc(Long storeId);
    List<DeliveryJpaEntity> findByCustomerKeycloakIdOrShipperKeycloakId(String customerKeycloakId, String shipperKeycloakId);
}
