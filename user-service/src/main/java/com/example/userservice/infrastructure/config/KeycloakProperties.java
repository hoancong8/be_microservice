package com.example.userservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "keycloak")
public record KeycloakProperties(
        String url,
        String realm,
        String clientId,
        String adminRealm,
        String adminClientId,
        String adminUsername,
        String adminPassword,
        String defaultRole
) {
}
