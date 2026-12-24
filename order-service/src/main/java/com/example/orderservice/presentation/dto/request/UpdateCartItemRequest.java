package com.example.orderservice.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateCartItemRequest(
        @NotNull(message = "Số lượng không được để trống") Integer quantity
) {
}
