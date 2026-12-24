package com.example.deliveryservice.application.port.output;

import com.example.deliveryservice.domain.model.Delivery;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepositoryPort {
    Optional<Delivery> findById(Long id);
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByStatus(String status);
    List<Delivery> findByStoreId(Long storeId);
    List<Delivery> findByUserOrShipper(String keycloakId);
    Delivery save(Delivery delivery);
}
