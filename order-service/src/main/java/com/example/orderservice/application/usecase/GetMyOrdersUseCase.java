package com.example.orderservice.application.usecase;

import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.domain.model.Order;

import java.util.List;

public class GetMyOrdersUseCase {

    private final OrderRepositoryPort orderRepository;

    public GetMyOrdersUseCase(OrderRepositoryPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> execute(String keycloakId) {
        return orderRepository.findByKeycloakId(keycloakId);
    }
}
