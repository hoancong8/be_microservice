package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.domain.model.User;

public class GetOrCreateProfileUseCase {

    private final UserRepositoryPort userRepository;

    public GetOrCreateProfileUseCase(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    /** Lấy hồ sơ nghiệp vụ theo keycloakId; tự tạo mới nếu user đăng nhập lần đầu (Lazy Sync). */
    public User execute(String keycloakId, String defaultFullName) {
        return userRepository.findByKeycloakId(keycloakId)
                .orElseGet(() -> userRepository.save(User.createInitial(keycloakId, defaultFullName)));
    }
}
