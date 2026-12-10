package com.example.userservice.presentation.dto.response;

import com.example.userservice.domain.model.User;

public record UserResponse(
        Long id,
        String keycloakId,
        String fullName,
        String phone,
        String defaultAddress,
        Integer points,
        String tier
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getKeycloakId(),
                user.getFullName(),
                user.getPhone(),
                user.getDefaultAddress(),
                user.getPoints(),
                user.getTier()
        );
    }
}
