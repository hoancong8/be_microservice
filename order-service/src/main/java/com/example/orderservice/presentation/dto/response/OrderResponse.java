package com.example.orderservice.presentation.dto.response;

import com.example.orderservice.domain.model.Order;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        String keycloakId,
        Long productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        String status
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getKeycloakId(),
                order.getProductId(),
                order.getProductName(),
                order.getUnitPrice(),
                order.getQuantity(),
                order.getStatus()
        );
    }
}
