package com.example.orderservice.application.port.output;

import com.example.orderservice.domain.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepositoryPort {
    Optional<Order> findById(Long id);
    List<Order> findByKeycloakId(String keycloakId);
    List<Order> findByStoreId(Long storeId);
    Order save(Order order);
}
