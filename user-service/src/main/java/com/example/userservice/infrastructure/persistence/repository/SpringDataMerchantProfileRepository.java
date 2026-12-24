package com.example.userservice.infrastructure.persistence.repository;

import com.example.userservice.infrastructure.persistence.entity.MerchantProfileJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataMerchantProfileRepository extends JpaRepository<MerchantProfileJpaEntity, Long> {
    Optional<MerchantProfileJpaEntity> findByKeycloakId(String keycloakId);
    List<MerchantProfileJpaEntity> findByApprovalStatus(String approvalStatus);
}
