package com.example.orderservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import java.util.List;

public record CreateOrderRequest(
        Long productId,
        @Min(value = 1, message = "Số lượng phải >= 1") Integer quantity,
        @Valid List<CartItemRequest> items,
        String shippingAddress,
        String shippingPhone,
        Double shippingLat,
        Double shippingLng,
        String voucherCode
) {
}
