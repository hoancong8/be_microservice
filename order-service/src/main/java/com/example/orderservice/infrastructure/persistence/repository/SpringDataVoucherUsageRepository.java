package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.VoucherUsageJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataVoucherUsageRepository extends JpaRepository<VoucherUsageJpaEntity, Long> {

    long countByVoucherIdAndUserKeycloakIdAndStatusIn(Long voucherId, String userKeycloakId, List<String> statuses);

    @EntityGraph(attributePaths = {"voucher"})
    List<VoucherUsageJpaEntity> findByOrderIdAndStatus(Long orderId, String status);
}
