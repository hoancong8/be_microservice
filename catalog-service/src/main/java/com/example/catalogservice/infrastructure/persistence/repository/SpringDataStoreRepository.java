package com.example.catalogservice.infrastructure.persistence.repository;

import com.example.catalogservice.infrastructure.persistence.entity.StoreJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataStoreRepository extends JpaRepository<StoreJpaEntity, Long> {
    Optional<StoreJpaEntity> findByOwnerKeycloakId(String ownerKeycloakId);
}
