package com.example.deliveryservice.application.usecase;

import com.example.deliveryservice.application.port.output.NotificationRepositoryPort;
import com.example.deliveryservice.domain.model.Notification;

import java.util.List;

public class GetMyNotificationsUseCase {

    private final NotificationRepositoryPort notificationRepository;

    public GetMyNotificationsUseCase(NotificationRepositoryPort notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> execute(String recipientKeycloakId) {
        return notificationRepository.findByRecipientKeycloakId(recipientKeycloakId);
    }
}
