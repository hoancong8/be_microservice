package com.example.catalogservice.application.usecase;

import com.example.catalogservice.application.port.output.StoreRepositoryPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.catalogservice.domain.model.Store;

import java.util.List;

public class ManageStoreUseCase {

    private final StoreRepositoryPort storeRepository;

    public ManageStoreUseCase(StoreRepositoryPort storeRepository) {
        this.storeRepository = storeRepository;
    }

    public List<Store> getAll() {
        return storeRepository.findAll();
    }

    public Store create(String ownerKeycloakId, String name, String description) {
        if (storeRepository.findByOwnerKeycloakId(ownerKeycloakId).isPresent()) {
            throw new DomainException(DomainErrorType.CONFLICT, "Mỗi merchant chỉ được tạo 1 cửa hàng");
        }
        return storeRepository.save(new Store(null, ownerKeycloakId, name, description));
    }
}
