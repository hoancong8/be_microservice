package com.example.deliveryservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CompleteDeliveryRequest(
        @NotBlank(message = "Mã OTP không được để trống") String otpCode
) {
}
