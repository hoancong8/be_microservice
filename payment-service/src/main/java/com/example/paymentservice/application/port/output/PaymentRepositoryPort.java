package com.example.paymentservice.application.port.output;

import com.example.paymentservice.domain.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentRepositoryPort {
    Optional<Payment> findById(Long id);
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    List<Payment> findByCustomerKeycloakId(String customerKeycloakId);
    Payment save(Payment payment);
}
