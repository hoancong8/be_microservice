package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.CartItemJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataCartItemRepository extends JpaRepository<CartItemJpaEntity, Long> {
    List<CartItemJpaEntity> findByKeycloakIdOrderByUpdatedAtDesc(String keycloakId);
    Optional<CartItemJpaEntity> findByKeycloakIdAndProductId(String keycloakId, Long productId);
    void deleteByKeycloakIdAndProductId(String keycloakId, Long productId);
    void deleteByKeycloakIdAndProductIdIn(String keycloakId, List<Long> productIds);
    void deleteByKeycloakId(String keycloakId);
}
