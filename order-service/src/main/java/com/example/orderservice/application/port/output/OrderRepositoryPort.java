package com.example.orderservice.application.port.output;

import com.example.orderservice.domain.model.Order;

import java.util.List;

public interface OrderRepositoryPort {
    List<Order> findByKeycloakId(String keycloakId);
    Order save(Order order);
}
