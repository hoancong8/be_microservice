package com.example.deliveryservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdatePackingProofRequest(
        @NotBlank(message = "packingProofUrl không được để trống") String packingProofUrl
) {
}
