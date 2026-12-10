package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.domain.model.User;

public class RegisterUserUseCase {

    private final KeycloakAuthPort keycloakAuth;
    private final UserRepositoryPort userRepository;

    public RegisterUserUseCase(KeycloakAuthPort keycloakAuth, UserRepositoryPort userRepository) {
        this.keycloakAuth = keycloakAuth;
        this.userRepository = userRepository;
    }

    /** Tạo tài khoản trên Keycloak (role CUSTOMER) và khởi tạo hồ sơ nghiệp vụ trong user_db. */
    public User execute(String username, String email, String password, String fullName) {
        String keycloakId = keycloakAuth.register(username, email, password, fullName);
        return userRepository.save(User.createInitial(keycloakId, fullName));
    }
}
