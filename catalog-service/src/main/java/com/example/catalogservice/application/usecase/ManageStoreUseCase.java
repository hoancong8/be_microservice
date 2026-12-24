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

    public Store getById(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy cửa hàng: " + id));
    }

    public Store getMyStore(String ownerKeycloakId) {
        return storeRepository.findByOwnerKeycloakId(ownerKeycloakId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa tạo cửa hàng"));
    }

    public Store create(String ownerKeycloakId, String name, String description,
                        String address, Double lat, Double lng) {
        if (storeRepository.findByOwnerKeycloakId(ownerKeycloakId).isPresent()) {
            throw new DomainException(DomainErrorType.CONFLICT, "Mỗi merchant chỉ được tạo 1 cửa hàng");
        }
        return storeRepository.save(Store.create(ownerKeycloakId, name, description, address, lat, lng));
    }

    public Store updateMyStore(String ownerKeycloakId, String name, String description,
                               String address, Double lat, Double lng, String status) {
        Store store = getMyStore(ownerKeycloakId);
        store.update(name, description, address, lat, lng, status);
        return storeRepository.save(store);
    }
}
