package com.example.deliveryservice.infrastructure.persistence.repository;

import com.example.deliveryservice.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataNotificationRepository extends JpaRepository<NotificationJpaEntity, Long> {
    List<NotificationJpaEntity> findByRecipientKeycloakIdOrderByCreatedAtDesc(String recipientKeycloakId);
}
