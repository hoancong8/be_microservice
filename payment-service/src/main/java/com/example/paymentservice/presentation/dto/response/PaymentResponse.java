package com.example.paymentservice.presentation.dto.response;

import com.example.paymentservice.domain.model.Payment;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        String customerKeycloakId,
        BigDecimal amount,
        String method,
        String status,
        String idempotencyKey,
        String transactionRef,
        Instant createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getCustomerKeycloakId(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getIdempotencyKey(),
                payment.getTransactionRef(),
                payment.getCreatedAt()
        );
    }
}
