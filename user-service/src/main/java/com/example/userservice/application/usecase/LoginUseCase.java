package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;

public class LoginUseCase {

    private final KeycloakAuthPort keycloakAuth;

    public LoginUseCase(KeycloakAuthPort keycloakAuth) {
        this.keycloakAuth = keycloakAuth;
    }

    public KeycloakAuthPort.AuthTokenResult execute(String username, String password) {
        return keycloakAuth.login(username, password);
    }
}
