package com.example.deliveryservice.application.port.output;

import com.example.deliveryservice.domain.model.Notification;

import java.util.List;

public interface NotificationRepositoryPort {
    List<Notification> findByRecipientKeycloakId(String recipientKeycloakId);
    Notification save(Notification notification);
}
