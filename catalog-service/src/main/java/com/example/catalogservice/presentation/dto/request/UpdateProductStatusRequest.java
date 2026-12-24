package com.example.catalogservice.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(
        @NotNull(message = "isActive không được để trống") Boolean isActive
) {
}
