package com.example.catalogservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Store {
    private Long id;
    private String ownerKeycloakId;
    private String name;
    private String description;
    private String address;
    private Double lat;
    private Double lng;
    private String status;

    public static Store create(String ownerKeycloakId, String name, String description,
                               String address, Double lat, Double lng) {
        return new Store(null, ownerKeycloakId, name, description, address, lat, lng, "ACTIVE");
    }

    public void update(String name, String description, String address, Double lat, Double lng, String status) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.lat = lat;
        this.lng = lng;
        if (status != null && !status.isBlank()) {
            this.status = status.trim().toUpperCase();
        }
    }
}
