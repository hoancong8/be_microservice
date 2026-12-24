package com.example.orderservice.presentation.dto.response;

import com.example.orderservice.domain.model.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderCode,
        String keycloakId,
        Long storeId,
        Long productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotalAmount,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        String appliedVoucherCode,
        String shippingAddress,
        String shippingPhone,
        Double shippingLat,
        Double shippingLng,
        String status,
        Instant createdAt,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems() == null
                ? Collections.emptyList()
                : order.getItems().stream().map(OrderItemResponse::from).toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderCode(),
                order.getKeycloakId(),
                order.getStoreId(),
                order.getProductId(),
                order.getProductName(),
                order.getUnitPrice(),
                order.getQuantity(),
                order.getSubtotalAmount(),
                order.getDiscountAmount(),
                order.getTotalAmount(),
                order.getAppliedVoucherCode(),
                order.getShippingAddress(),
                order.getShippingPhone(),
                order.getShippingLat(),
                order.getShippingLng(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses
        );
    }
}
