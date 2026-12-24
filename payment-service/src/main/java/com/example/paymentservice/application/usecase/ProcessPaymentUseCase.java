package com.example.paymentservice.application.usecase;

import com.example.paymentservice.application.port.output.PaymentRepositoryPort;
import com.example.paymentservice.domain.model.Payment;

import java.math.BigDecimal;

public class ProcessPaymentUseCase {

    private final PaymentRepositoryPort paymentRepository;

    public ProcessPaymentUseCase(PaymentRepositoryPort paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /** Xử lý thanh toán có kiểm tra idempotencyKey để tránh trừ tiền 2 lần khi request bị gửi lặp. */
    public Payment execute(Long orderId, String customerKeycloakId, BigDecimal amount,
                           String method, String idempotencyKey) {
        return paymentRepository.findByIdempotencyKey(idempotencyKey)
                .orElseGet(() -> paymentRepository.save(
                        Payment.initiate(orderId, customerKeycloakId, amount, method, idempotencyKey)
                ));
    }
}
