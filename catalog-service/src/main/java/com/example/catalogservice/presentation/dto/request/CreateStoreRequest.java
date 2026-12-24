package com.example.catalogservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateStoreRequest(
        @NotBlank(message = "Tên cửa hàng không được để trống") String name,
        String description,
        String address,
        Double lat,
        Double lng,
        String status
) {
}
