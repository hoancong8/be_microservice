package com.example.userservice.application.port.output;

public interface KeycloakAuthPort {

    String register(String username, String email, String password, String fullName);

    AuthTokenResult login(String username, String password);

    record AuthTokenResult(String accessToken, String refreshToken, long expiresIn, String tokenType) {
    }
}
