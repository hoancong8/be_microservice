package com.example.orderservice.infrastructure.persistence.adapter;

import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderItem;
import com.example.orderservice.infrastructure.persistence.entity.OrderItemJpaEntity;
import com.example.orderservice.infrastructure.persistence.entity.OrderJpaEntity;
import com.example.orderservice.infrastructure.persistence.repository.SpringDataOrderItemRepository;
import com.example.orderservice.infrastructure.persistence.repository.SpringDataOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final SpringDataOrderRepository springDataRepository;
    private final SpringDataOrderItemRepository orderItemRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return springDataRepository.findById(id)
                .map(entity -> toDomain(entity, loadItems(entity)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByKeycloakId(String keycloakId) {
        return toDomainList(springDataRepository.findByKeycloakIdOrderByCreatedAtDesc(keycloakId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByStoreId(Long storeId) {
        return toDomainList(springDataRepository.findByStoreIdOrderByCreatedAtDesc(storeId));
    }

    @Override
    @Transactional
    public Order save(Order domain) {
        boolean isNew = domain.getId() == null;
        OrderJpaEntity entity = !isNew
                ? springDataRepository.findById(domain.getId()).orElseGet(OrderJpaEntity::new)
                : new OrderJpaEntity();
        entity.setKeycloakId(domain.getKeycloakId());
        entity.setStoreId(domain.getStoreId());
        entity.setProductId(domain.getProductId());
        entity.setProductName(domain.getProductName());
        entity.setUnitPrice(domain.getUnitPrice());
        entity.setQuantity(domain.getQuantity());
        entity.setSubtotalAmount(domain.getSubtotalAmount());
        entity.setDiscountAmount(domain.getDiscountAmount());
        entity.setTotalAmount(domain.getTotalAmount());
        entity.setAppliedVoucherCode(domain.getAppliedVoucherCode());
        entity.setShippingAddress(domain.getShippingAddress());
        entity.setShippingPhone(domain.getShippingPhone());
        entity.setShippingLat(domain.getShippingLat());
        entity.setShippingLng(domain.getShippingLng());
        entity.setStatus(domain.getStatus());
        OrderJpaEntity savedOrder = springDataRepository.saveAndFlush(entity);

        List<OrderItem> savedItems;
        if (isNew && domain.getItems() != null && !domain.getItems().isEmpty()) {
            List<OrderItemJpaEntity> itemEntities = domain.getItems().stream().map(item -> {
                OrderItemJpaEntity ie = new OrderItemJpaEntity();
                ie.setOrder(savedOrder);
                ie.setProductId(item.getProductId());
                ie.setProductNameSnapshot(item.getProductName());
                ie.setUnitPriceSnapshot(item.getUnitPrice());
                ie.setQuantity(item.getQuantity());
                return ie;
            }).toList();
            savedItems = orderItemRepository.saveAll(itemEntities).stream()
                    .map(this::toItemDomain)
                    .toList();
        } else {
            savedItems = loadItems(savedOrder);
        }
        return toDomain(savedOrder, savedItems);
    }

    private List<Order> toDomainList(List<OrderJpaEntity> orders) {
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> orderIds = orders.stream().map(OrderJpaEntity::getId).toList();
        Map<Long, List<OrderItem>> itemsMap = new HashMap<>();
        for (OrderItemJpaEntity item : orderItemRepository.findByOrderIdIn(orderIds)) {
            itemsMap.computeIfAbsent(item.getOrder().getId(), k -> new ArrayList<>())
                    .add(toItemDomain(item));
        }
        return orders.stream()
                .map(o -> toDomain(o, itemsMap.getOrDefault(o.getId(), fallbackItemList(o))))
                .toList();
    }

    private List<OrderItem> loadItems(OrderJpaEntity order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId()).stream()
                .map(this::toItemDomain)
                .toList();
        return items.isEmpty() ? fallbackItemList(order) : items;
    }

    private List<OrderItem> fallbackItemList(OrderJpaEntity entity) {
        return List.of(new OrderItem(
                null,
                entity.getProductId(),
                entity.getProductName(),
                entity.getUnitPrice(),
                entity.getQuantity()
        ));
    }

    private OrderItem toItemDomain(OrderItemJpaEntity entity) {
        return new OrderItem(
                entity.getId(),
                entity.getProductId(),
                entity.getProductNameSnapshot(),
                entity.getUnitPriceSnapshot(),
                entity.getQuantity()
        );
    }

    private Order toDomain(OrderJpaEntity entity, List<OrderItem> items) {
        return new Order(
                entity.getId(),
                entity.getOrderCode(),
                entity.getKeycloakId(),
                entity.getStoreId(),
                entity.getProductId(),
                entity.getProductName(),
                entity.getUnitPrice(),
                entity.getQuantity(),
                entity.getSubtotalAmount() != null ? entity.getSubtotalAmount() : entity.getTotalAmount(),
                entity.getDiscountAmount() != null ? entity.getDiscountAmount() : BigDecimal.ZERO,
                entity.getTotalAmount(),
                entity.getAppliedVoucherCode(),
                entity.getShippingAddress(),
                entity.getShippingPhone(),
                entity.getShippingLat(),
                entity.getShippingLng(),
                entity.getStatus(),
                entity.getCreatedAt(),
                items
        );
    }
}
