package com.example.orderservice.infrastructure.persistence.adapter;

import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.infrastructure.persistence.entity.OrderJpaEntity;
import com.example.orderservice.infrastructure.persistence.repository.SpringDataOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final SpringDataOrderRepository springDataRepository;

    @Override
    public List<Order> findByKeycloakId(String keycloakId) {
        return springDataRepository.findByKeycloakId(keycloakId).stream().map(this::toDomain).toList();
    }

    @Override
    public Order save(Order domain) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(domain.getId());
        entity.setKeycloakId(domain.getKeycloakId());
        entity.setProductId(domain.getProductId());
        entity.setProductName(domain.getProductName());
        entity.setUnitPrice(domain.getUnitPrice());
        entity.setQuantity(domain.getQuantity());
        entity.setStatus(domain.getStatus());
        return toDomain(springDataRepository.save(entity));
    }

    private Order toDomain(OrderJpaEntity entity) {
        return new Order(
                entity.getId(),
                entity.getKeycloakId(),
                entity.getProductId(),
                entity.getProductName(),
                entity.getUnitPrice(),
                entity.getQuantity(),
                entity.getStatus()
        );
    }
}
