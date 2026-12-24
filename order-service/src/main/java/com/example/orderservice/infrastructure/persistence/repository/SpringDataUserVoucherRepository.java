package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.UserVoucherJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataUserVoucherRepository extends JpaRepository<UserVoucherJpaEntity, Long> {

    @EntityGraph(attributePaths = {"voucher"})
    Optional<UserVoucherJpaEntity> findByVoucherIdAndUserKeycloakId(Long voucherId, String userKeycloakId);

    @EntityGraph(attributePaths = {"voucher"})
    List<UserVoucherJpaEntity> findByUserKeycloakIdOrderBySavedAtDesc(String userKeycloakId);
}
