package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataOrderRepository extends JpaRepository<OrderJpaEntity, Long> {
    List<OrderJpaEntity> findByKeycloakIdOrderByCreatedAtDesc(String keycloakId);
    List<OrderJpaEntity> findByStoreIdOrderByCreatedAtDesc(Long storeId);
}
