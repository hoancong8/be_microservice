package com.example.userservice.application.port.output;

import com.example.userservice.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findByKeycloakId(String keycloakId);
    User save(User user);
}
