package com.example.deliveryservice.application.port.output;

public interface OrderClientPort {

    OrderInfo fetchOrder(Long orderId, String authorizationHeader);

    void syncOrderStatus(Long orderId, String status);

    record OrderInfo(
            Long id,
            Long storeId,
            String keycloakId,
            String shippingAddress,
            Double shippingLat,
            Double shippingLng,
            String status
    ) {
    }
}
