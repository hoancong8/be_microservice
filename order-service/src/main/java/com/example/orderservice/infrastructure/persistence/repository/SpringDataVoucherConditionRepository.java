package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.VoucherConditionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataVoucherConditionRepository extends JpaRepository<VoucherConditionJpaEntity, Long> {
    List<VoucherConditionJpaEntity> findByVoucherIdIn(List<Long> voucherIds);
    List<VoucherConditionJpaEntity> findByVoucherId(Long voucherId);
    void deleteByVoucherIdAndConditionType(Long voucherId, String conditionType);
}
