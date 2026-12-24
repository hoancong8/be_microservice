package com.example.paymentservice.application.usecase;

import com.example.paymentservice.application.port.output.PaymentRepositoryPort;
import com.example.paymentservice.domain.model.Payment;

import java.util.List;

public class GetMyPaymentsUseCase {

    private final PaymentRepositoryPort paymentRepository;

    public GetMyPaymentsUseCase(PaymentRepositoryPort paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public List<Payment> execute(String customerKeycloakId) {
        return paymentRepository.findByCustomerKeycloakId(customerKeycloakId);
    }
}
