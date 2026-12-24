package com.example.paymentservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.paymentservice.application.port.output.PaymentRepositoryPort;
import com.example.paymentservice.domain.model.Payment;

public class RefundPaymentUseCase {

    private final PaymentRepositoryPort paymentRepository;

    public RefundPaymentUseCase(PaymentRepositoryPort paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment execute(Long paymentId, String requesterKeycloakId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy giao dịch: " + paymentId));
        payment.refund(requesterKeycloakId);
        return paymentRepository.save(payment);
    }
}
