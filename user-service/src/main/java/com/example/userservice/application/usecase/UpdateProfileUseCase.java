package com.example.userservice.application.usecase;

import com.example.userservice.application.port.output.UserRepositoryPort;
import com.example.userservice.domain.model.User;

public class UpdateProfileUseCase {

    private final UserRepositoryPort userRepository;
    private final GetOrCreateProfileUseCase getOrCreateProfileUseCase;

    public UpdateProfileUseCase(UserRepositoryPort userRepository,
                                GetOrCreateProfileUseCase getOrCreateProfileUseCase) {
        this.userRepository = userRepository;
        this.getOrCreateProfileUseCase = getOrCreateProfileUseCase;
    }

    public User execute(String keycloakId, String fallbackName,
                        String fullName, String phone, String defaultAddress) {
        User user = getOrCreateProfileUseCase.execute(keycloakId, fallbackName);
        user.updateProfile(fullName, phone, defaultAddress);
        return userRepository.save(user);
    }
}
