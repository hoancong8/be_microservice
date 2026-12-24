package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;

public class LogoutUseCase {

    private final KeycloakAuthPort keycloakAuth;

    public LogoutUseCase(KeycloakAuthPort keycloakAuth) {
        this.keycloakAuth = keycloakAuth;
    }

    public void execute(String refreshToken) {
        keycloakAuth.logout(refreshToken);
    }
}
