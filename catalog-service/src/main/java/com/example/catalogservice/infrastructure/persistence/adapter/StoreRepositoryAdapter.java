package com.example.catalogservice.infrastructure.persistence.adapter;

import com.example.catalogservice.application.port.output.StoreRepositoryPort;
import com.example.catalogservice.domain.model.Store;
import com.example.catalogservice.infrastructure.persistence.entity.StoreJpaEntity;
import com.example.catalogservice.infrastructure.persistence.repository.SpringDataStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StoreRepositoryAdapter implements StoreRepositoryPort {

    private final SpringDataStoreRepository springDataRepository;

    @Override
    public List<Store> findAll() {
        return springDataRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Store> findById(Long id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Store> findByOwnerKeycloakId(String ownerKeycloakId) {
        return springDataRepository.findByOwnerKeycloakId(ownerKeycloakId).map(this::toDomain);
    }

    @Override
    public Store save(Store store) {
        StoreJpaEntity entity = new StoreJpaEntity();
        entity.setId(store.getId());
        entity.setOwnerKeycloakId(store.getOwnerKeycloakId());
        entity.setName(store.getName());
        entity.setDescription(store.getDescription());
        return toDomain(springDataRepository.save(entity));
    }

    private Store toDomain(StoreJpaEntity entity) {
        return new Store(entity.getId(), entity.getOwnerKeycloakId(), entity.getName(), entity.getDescription());
    }
}
