package com.example.paymentservice.infrastructure.persistence.adapter;

import com.example.paymentservice.application.port.output.PaymentRepositoryPort;
import com.example.paymentservice.domain.model.Payment;
import com.example.paymentservice.infrastructure.persistence.entity.PaymentJpaEntity;
import com.example.paymentservice.infrastructure.persistence.repository.SpringDataPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final SpringDataPaymentRepository springDataRepository;

    @Override
    public Optional<Payment> findById(Long id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
        return springDataRepository.findByIdempotencyKey(idempotencyKey).map(this::toDomain);
    }

    @Override
    public List<Payment> findByCustomerKeycloakId(String customerKeycloakId) {
        return springDataRepository.findByCustomerKeycloakId(customerKeycloakId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Payment save(Payment domain) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(domain.getId());
        entity.setOrderId(domain.getOrderId());
        entity.setCustomerKeycloakId(domain.getCustomerKeycloakId());
        entity.setAmount(domain.getAmount());
        entity.setMethod(domain.getMethod());
        entity.setStatus(domain.getStatus());
        entity.setIdempotencyKey(domain.getIdempotencyKey());
        entity.setTransactionRef(domain.getTransactionRef());
        entity.setCreatedAt(domain.getCreatedAt());
        return toDomain(springDataRepository.save(entity));
    }

    private Payment toDomain(PaymentJpaEntity entity) {
        return new Payment(
                entity.getId(),
                entity.getOrderId(),
                entity.getCustomerKeycloakId(),
                entity.getAmount(),
                entity.getMethod(),
                entity.getStatus(),
                entity.getIdempotencyKey(),
                entity.getTransactionRef(),
                entity.getCreatedAt()
        );
    }
}
