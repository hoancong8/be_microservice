package com.example.deliveryservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    private Long id;
    private String recipientKeycloakId;
    private String title;
    private String message;
    private String type;
    private boolean isRead;
    private Instant createdAt;

    public static Notification create(String recipientKeycloakId, String title, String message, String type) {
        return new Notification(null, recipientKeycloakId, title, message, type, false, Instant.now());
    }
}
