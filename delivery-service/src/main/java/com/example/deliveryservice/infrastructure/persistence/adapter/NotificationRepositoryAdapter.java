package com.example.deliveryservice.infrastructure.persistence.adapter;

import com.example.deliveryservice.application.port.output.NotificationRepositoryPort;
import com.example.deliveryservice.domain.model.Notification;
import com.example.deliveryservice.infrastructure.persistence.entity.NotificationJpaEntity;
import com.example.deliveryservice.infrastructure.persistence.repository.SpringDataNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepositoryPort {

    private final SpringDataNotificationRepository springDataRepository;

    @Override
    public List<Notification> findByRecipientKeycloakId(String recipientKeycloakId) {
        return springDataRepository.findByRecipientKeycloakIdOrderByCreatedAtDesc(recipientKeycloakId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Notification save(Notification domain) {
        NotificationJpaEntity entity = new NotificationJpaEntity();
        entity.setId(domain.getId());
        entity.setRecipientKeycloakId(domain.getRecipientKeycloakId());
        entity.setTitle(domain.getTitle());
        entity.setMessage(domain.getMessage());
        entity.setType(domain.getType());
        entity.setRead(domain.isRead());
        entity.setCreatedAt(domain.getCreatedAt());
        return toDomain(springDataRepository.save(entity));
    }

    private Notification toDomain(NotificationJpaEntity entity) {
        return new Notification(
                entity.getId(),
                entity.getRecipientKeycloakId(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getType(),
                entity.isRead(),
                entity.getCreatedAt()
        );
    }
}
