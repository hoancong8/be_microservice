package com.example.orderservice.infrastructure.persistence.adapter;

import com.example.orderservice.application.port.output.CartRepositoryPort;
import com.example.orderservice.domain.model.CartItem;
import com.example.orderservice.infrastructure.persistence.entity.CartItemJpaEntity;
import com.example.orderservice.infrastructure.persistence.repository.SpringDataCartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartRepositoryAdapter implements CartRepositoryPort {

    private final SpringDataCartItemRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<CartItem> findByKeycloakId(String keycloakId) {
        return repository.findByKeycloakIdOrderByUpdatedAtDesc(keycloakId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CartItem> findByKeycloakIdAndProductId(String keycloakId, Long productId) {
        return repository.findByKeycloakIdAndProductId(keycloakId, productId).map(this::toDomain);
    }

    @Override
    @Transactional
    public CartItem save(CartItem domain) {
        CartItemJpaEntity entity = domain.getId() != null
                ? repository.findById(domain.getId()).orElseGet(CartItemJpaEntity::new)
                : new CartItemJpaEntity();
        entity.setKeycloakId(domain.getKeycloakId());
        entity.setStoreId(domain.getStoreId());
        entity.setProductId(domain.getProductId());
        entity.setProductNameSnapshot(domain.getProductName());
        entity.setUnitPriceSnapshot(domain.getUnitPrice());
        entity.setImageUrlSnapshot(domain.getImageUrl());
        entity.setQuantity(domain.getQuantity());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional
    public void deleteByKeycloakIdAndProductId(String keycloakId, Long productId) {
        repository.deleteByKeycloakIdAndProductId(keycloakId, productId);
    }

    @Override
    @Transactional
    public void deleteByKeycloakIdAndProductIdIn(String keycloakId, List<Long> productIds) {
        if (productIds != null && !productIds.isEmpty()) {
            repository.deleteByKeycloakIdAndProductIdIn(keycloakId, productIds);
        }
    }

    @Override
    @Transactional
    public void deleteByKeycloakId(String keycloakId) {
        repository.deleteByKeycloakId(keycloakId);
    }

    private CartItem toDomain(CartItemJpaEntity entity) {
        return new CartItem(
                entity.getId(),
                entity.getKeycloakId(),
                entity.getStoreId(),
                entity.getProductId(),
                entity.getProductNameSnapshot(),
                entity.getUnitPriceSnapshot(),
                entity.getImageUrlSnapshot(),
                entity.getQuantity(),
                entity.getUpdatedAt()
        );
    }
}
