package com.example.orderservice.infrastructure.persistence.repository;

import com.example.orderservice.infrastructure.persistence.entity.OrderVoucherJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOrderVoucherRepository extends JpaRepository<OrderVoucherJpaEntity, Long> {
}
