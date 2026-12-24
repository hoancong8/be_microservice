package com.example.orderservice.application.port.output;

import com.example.orderservice.domain.model.CartItem;

import java.util.List;
import java.util.Optional;

public interface CartRepositoryPort {
    List<CartItem> findByKeycloakId(String keycloakId);
    Optional<CartItem> findByKeycloakIdAndProductId(String keycloakId, Long productId);
    CartItem save(CartItem item);
    void deleteByKeycloakIdAndProductId(String keycloakId, Long productId);
    void deleteByKeycloakIdAndProductIdIn(String keycloakId, List<Long> productIds);
    void deleteByKeycloakId(String keycloakId);
}
