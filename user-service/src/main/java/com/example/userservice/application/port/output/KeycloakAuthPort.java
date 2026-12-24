package com.example.userservice.application.port.output;

public interface KeycloakAuthPort {

    String register(String username, String email, String password, String fullName);

    AuthTokenResult login(String username, String password);

    AuthTokenResult refreshToken(String refreshToken);

    void logout(String refreshToken);

    void sendForgotPasswordEmail(String email);

    void assignRealmRole(String keycloakId, String roleName);

    record AuthTokenResult(String accessToken, String refreshToken, long expiresIn, String tokenType) {
    }
}
