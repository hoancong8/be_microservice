package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;

public class RefreshTokenUseCase {

    private final KeycloakAuthPort keycloakAuth;

    public RefreshTokenUseCase(KeycloakAuthPort keycloakAuth) {
        this.keycloakAuth = keycloakAuth;
    }

    public KeycloakAuthPort.AuthTokenResult execute(String refreshToken) {
        return keycloakAuth.refreshToken(refreshToken);
    }
}
