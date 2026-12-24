package com.example.userservice.infrastructure.client;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.infrastructure.config.KeycloakProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Component
public class KeycloakAuthAdapter implements KeycloakAuthPort {

    private static final String OAUTH_GRANT_PASSWORD = "password";
    private static final String KEYCLOAK_ACTION_UPDATE_PASSWORD = "UPDATE_PASSWORD";

    private final RestClient keycloakClient;
    private final KeycloakProperties props;

    public KeycloakAuthAdapter(KeycloakProperties props) {
        this.props = props;
        this.keycloakClient = RestClient.builder().baseUrl(props.url()).build();
    }

    @Override
    public String register(String username, String email, String password, String fullName) {
        String adminToken = fetchAdminToken();

        Map<String, Object> payload = Map.of(
                "username", username,
                "email", email,
                "firstName", fullName,
                "lastName", "",
                "enabled", true,
                "emailVerified", true,
                "credentials", List.of(Map.of(
                        "type", OAUTH_GRANT_PASSWORD,
                        "value", password,
                        "temporary", false
                ))
        );

        String keycloakId;
        try {
            ResponseEntity<Void> response = keycloakClient.post()
                    .uri("/admin/realms/{realm}/users", props.realm())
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

        tryAssignRole(adminToken, keycloakId, props.defaultRole(), false);
        return keycloakId;
    }

    @Override
    public AuthTokenResult login(String username, String password) {
        return fetchToken(props.realm(), props.clientId(), username, password);
    }

    @Override
    public AuthTokenResult refreshToken(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("client_id", props.clientId());
        form.add("refresh_token", refreshToken);
        return postTokenForm(props.realm(), form, "Refresh token không hợp lệ hoặc đã hết hạn");
    }

    @Override
    public void logout(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", props.clientId());
        form.add("refresh_token", refreshToken);

        try {
            keycloakClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/logout", props.realm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Refresh token không hợp lệ hoặc đã hết hạn");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới Keycloak");
        }
    }

    @Override
    public void sendForgotPasswordEmail(String email) {
        String adminToken = fetchAdminToken();
        try {
            List<KeycloakUserSummary> users = keycloakClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/admin/realms/{realm}/users")
                            .queryParam("email", email)
                            .queryParam("exact", true)
                            .build(props.realm()))
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (users == null || users.isEmpty()) {
                return;
            }

            String userId = users.get(0).id();
            keycloakClient.put()
                    .uri("/admin/realms/{realm}/users/{id}/execute-actions-email", props.realm(), userId)
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(KEYCLOAK_ACTION_UPDATE_PASSWORD))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE,
                    "Keycloak chưa cấu hình Email SMTP hoặc không gửi được email đặt lại mật khẩu");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới Keycloak");
        }
    }

    @Override
    public void assignRealmRole(String keycloakId, String roleName) {
        String adminToken = fetchAdminToken();
        tryAssignRole(adminToken, keycloakId, roleName, true);
    }

    private String fetchAdminToken() {
        return fetchToken(props.adminRealm(), props.adminClientId(),
                props.adminUsername(), props.adminPassword()).accessToken();
    }

    private AuthTokenResult fetchToken(String targetRealm, String targetClientId,
                                       String username, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", OAUTH_GRANT_PASSWORD);
        form.add("client_id", targetClientId);
        form.add("username", username);
        form.add("password", password);
        return postTokenForm(targetRealm, form, "Sai tài khoản hoặc mật khẩu");
    }

    private AuthTokenResult postTokenForm(String targetRealm, MultiValueMap<String, String> form, String errorMessage) {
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
            throw new DomainException(DomainErrorType.UNAUTHORIZED, errorMessage);
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới Keycloak");
        }
    }

    private void tryAssignRole(String adminToken, String keycloakId, String roleName, boolean required) {
        try {
            RoleRepresentation role = keycloakClient.get()
                    .uri("/admin/realms/{realm}/roles/{roleName}", props.realm(), roleName)
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(RoleRepresentation.class);
            if (role == null) {
                return;
            }
            keycloakClient.post()
                    .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", props.realm(), keycloakId)
                    .header("Authorization", "Bearer " + adminToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(role))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            if (required) {
                throw new DomainException(DomainErrorType.BAD_REQUEST,
                        "Chưa tạo role '" + roleName + "' trong Realm roles của Keycloak");
            }
        } catch (ResourceAccessException ex) {
            if (required) {
                throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới Keycloak");
            }
        }
    }

    private record KeycloakTokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("refresh_token") String refreshToken,
            @JsonProperty("expires_in") long expiresIn,
            @JsonProperty("token_type") String tokenType
    ) {
    }

    private record KeycloakUserSummary(String id, String username) {
    }

    private record RoleRepresentation(String id, String name) {
    }
}
