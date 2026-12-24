package com.example.orderservice.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateVoucherStatusRequest(
        @NotNull(message = "active không được để trống") Boolean active
) {
}
