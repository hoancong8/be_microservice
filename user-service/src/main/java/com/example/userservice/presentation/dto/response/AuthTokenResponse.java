package com.example.userservice.presentation.dto.response;

import com.example.userservice.application.port.output.KeycloakAuthPort;

public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        String tokenType
) {
    public static AuthTokenResponse from(KeycloakAuthPort.AuthTokenResult result) {
        return new AuthTokenResponse(
                result.accessToken(),
                result.refreshToken(),
                result.expiresIn(),
                result.tokenType()
        );
    }
}
