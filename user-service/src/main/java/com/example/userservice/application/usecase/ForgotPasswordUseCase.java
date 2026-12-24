package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;

public class ForgotPasswordUseCase {

    private final KeycloakAuthPort keycloakAuth;

    public ForgotPasswordUseCase(KeycloakAuthPort keycloakAuth) {
        this.keycloakAuth = keycloakAuth;
    }

    public void execute(String email) {
        keycloakAuth.sendForgotPasswordEmail(email);
    }
}
