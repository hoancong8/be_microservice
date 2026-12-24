package com.example.deliveryservice.presentation.dto.response;

import com.example.deliveryservice.domain.model.Delivery;

import java.time.Instant;

public record DeliveryResponse(
        Long id,
        String trackingCode,
        Long orderId,
        Long storeId,
        String customerKeycloakId,
        String shipperKeycloakId,
        String shippingType,
        String pickupAddress,
        Double pickupLat,
        Double pickupLng,
        String dropoffAddress,
        Double dropoffLat,
        Double dropoffLng,
        String otpCode,
        String packingProofUrl,
        String status,
        Instant assignedAt,
        Instant deliveredAt
) {
    public static DeliveryResponse from(Delivery delivery, boolean includeOtp) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getTrackingCode(),
                delivery.getOrderId(),
                delivery.getStoreId(),
                delivery.getCustomerKeycloakId(),
                delivery.getShipperKeycloakId(),
                delivery.getShippingType(),
                delivery.getPickupAddress(),
                delivery.getPickupLat(),
                delivery.getPickupLng(),
                delivery.getDropoffAddress(),
                delivery.getDropoffLat(),
                delivery.getDropoffLng(),
                includeOtp ? delivery.getOtpCode() : null,
                delivery.getPackingProofUrl(),
                delivery.getStatus(),
                delivery.getAssignedAt(),
                delivery.getDeliveredAt()
        );
    }
}
