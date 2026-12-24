package com.example.userservice.presentation.dto.response;

import com.example.userservice.domain.model.ShipperProfile;

public record ShipperProfileResponse(
        Long id,
        String keycloakId,
        String vehicleType,
        String licensePlate,
        boolean isOnline,
        String approvalStatus,
        Double ratingAvg
) {
    public static ShipperProfileResponse from(ShipperProfile profile) {
        return new ShipperProfileResponse(
                profile.getId(),
                profile.getKeycloakId(),
                profile.getVehicleType(),
                profile.getLicensePlate(),
                profile.isOnline(),
                profile.getApprovalStatus(),
                profile.getRatingAvg()
        );
    }
}
