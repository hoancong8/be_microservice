package com.example.userservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ApplyShipperRequest(
        @NotBlank(message = "Loại xe không được để trống") String vehicleType,
        @NotBlank(message = "Biển số xe không được để trống") String licensePlate
) {
}
