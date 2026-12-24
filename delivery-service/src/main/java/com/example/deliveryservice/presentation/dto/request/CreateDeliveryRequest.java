package com.example.deliveryservice.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateDeliveryRequest(
        @NotNull(message = "orderId không được để trống") Long orderId,
        String shippingType,
        String packingProofUrl,
        String pickupAddress,
        Double pickupLat,
        Double pickupLng,
        String dropoffAddress,
        Double dropoffLat,
        Double dropoffLng
) {
}
