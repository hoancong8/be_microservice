package com.example.paymentservice.presentation.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotNull(message = "orderId không được để trống") Long orderId,
        @NotNull(message = "Số tiền không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Số tiền phải > 0") BigDecimal amount,
        @NotBlank(message = "Phương thức thanh toán không được để trống") String method,
        @NotBlank(message = "idempotencyKey không được để trống") String idempotencyKey
) {
}
