package com.example.orderservice.presentation.dto.response;

import com.example.orderservice.domain.model.CartItem;

import java.math.BigDecimal;
import java.time.Instant;

public record CartItemResponse(
        Long id,
        Long storeId,
        Long productId,
        String productName,
        BigDecimal unitPrice,
        String imageUrl,
        Integer quantity,
        BigDecimal lineSubtotal,
        Instant updatedAt
) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getStoreId(),
                item.getProductId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getImageUrl(),
                item.getQuantity(),
                item.lineSubtotal(),
                item.getUpdatedAt()
        );
    }
}
