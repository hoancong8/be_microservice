package com.example.userservice.infrastructure.client;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Component
public class KeycloakAuthAdapter implements KeycloakAuthPort {

    private final RestClient keycloakClient;
    private final String realm;
    private final String clientId;
    private final String adminUsername;
    private final String adminPassword;

    public KeycloakAuthAdapter(@Value("${keycloak.url}") String keycloakUrl,
                               @Value("${keycloak.realm}") String realm,
                               @Value("${keycloak.client-id}") String clientId,
                               @Value("${keycloak.admin-username}") String adminUsername,
                               @Value("${keycloak.admin-password}") String adminPassword) {
        this.keycloakClient = RestClient.builder().baseUrl(keycloakUrl).build();
        this.realm = realm;
        this.clientId = clientId;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public String register(String username, String email, String password, String fullName) {
        String adminToken = fetchToken("master", "admin-cli", adminUsername, adminPassword).accessToken();

        Map<String, Object> payload = Map.of(
                "username", username,
                "email", email,
                "firstName", fullName,
                "lastName", "",
                "enabled", true,
                "emailVerified", true,
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", password,
                        "temporary", false
                ))
        );

        String keycloakId;
        try {
            ResponseEntity<Void> response = keycloakClient.post()
                    .uri("/admin/realms/{realm}/users", realm)
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            URI location = response.getHeaders().getLocation();
            if (location == null) {
                throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Keycloak không trả về user ID");
            }
            String path = location.getPath();
            keycloakId = path.substring(path.lastIndexOf('/') + 1);
        } catch (HttpClientErrorException.Conflict ex) {
            throw new DomainException(DomainErrorType.CONFLICT, "Username hoặc email đã tồn tại");
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Thông tin đăng ký không hợp lệ");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới Keycloak");
        }

        assignDefaultCustomerRole(adminToken, keycloakId);
        return keycloakId;
    }

    @Override
    public AuthTokenResult login(String username, String password) {
        return fetchToken(realm, clientId, username, password);
    }

    private AuthTokenResult fetchToken(String targetRealm, String targetClientId,
                                       String username, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", targetClientId);
        form.add("username", username);
        form.add("password", password);

        try {
            KeycloakTokenResponse token = keycloakClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", targetRealm)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(KeycloakTokenResponse.class);
            if (token == null) {
                throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Keycloak không trả về token");
            }
            return new AuthTokenResult(token.accessToken(), token.refreshToken(), token.expiresIn(), token.tokenType());
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.BadRequest ex) {
            throw new DomainException(DomainErrorType.UNAUTHORIZED, "Sai tài khoản hoặc mật khẩu");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới Keycloak");
        }
    }

    private void assignDefaultCustomerRole(String adminToken, String keycloakId) {
        try {
            RoleRepresentation customerRole = keycloakClient.get()
                    .uri("/admin/realms/{realm}/roles/CUSTOMER", realm)
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(RoleRepresentation.class);
            if (customerRole == null) {
                return;
            }
            keycloakClient.post()
                    .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, keycloakId)
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(customerRole))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ignored) {
            // Bỏ qua nếu chưa tạo role CUSTOMER trong Keycloak
        }
    }

    private record KeycloakTokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("refresh_token") String refreshToken,
            @JsonProperty("expires_in") long expiresIn,
            @JsonProperty("token_type") String tokenType
    ) {
    }

    private record RoleRepresentation(String id, String name) {
    }
}
