package com.example.orderservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateOrderStatusRequest(
        @NotBlank(message = "status không được để trống") String status
) {
}
