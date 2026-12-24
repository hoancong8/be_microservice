package com.example.catalogservice.presentation.dto.response;

import com.example.catalogservice.domain.model.Store;

public record StoreResponse(
        Long id,
        String ownerKeycloakId,
        String name,
        String description,
        String address,
        Double lat,
        Double lng,
        String status
) {
    public static StoreResponse from(Store store) {
        return new StoreResponse(
                store.getId(),
                store.getOwnerKeycloakId(),
                store.getName(),
                store.getDescription(),
                store.getAddress(),
                store.getLat(),
                store.getLng(),
                store.getStatus()
        );
    }
}
