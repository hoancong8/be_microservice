package com.example.deliveryservice.application.port.output;

public interface CatalogClientPort {

    StoreInfo fetchMyStore(String authorizationHeader);

    record StoreInfo(
            Long id,
            String ownerKeycloakId,
            String name,
            String address,
            Double lat,
            Double lng
    ) {
    }
}
