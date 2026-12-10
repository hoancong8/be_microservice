package com.example.catalogservice.application.port.output;

import com.example.catalogservice.domain.model.Store;

import java.util.List;
import java.util.Optional;

public interface StoreRepositoryPort {
    List<Store> findAll();
    Optional<Store> findById(Long id);
    Optional<Store> findByOwnerKeycloakId(String ownerKeycloakId);
    Store save(Store store);
}
