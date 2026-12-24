package com.example.paymentservice.application.usecase;

import com.example.paymentservice.application.port.output.PaymentRepositoryPort;
import com.example.paymentservice.domain.model.Payment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessPaymentUseCaseTest {

    @Mock
    private PaymentRepositoryPort paymentRepository;

    @InjectMocks
    private ProcessPaymentUseCase processPaymentUseCase;

    @Test
    void execute_returnsExistingPaymentWhenIdempotencyKeyReused() {
        Payment existing = new Payment(1L, 10L, "cust-1", new BigDecimal("50000"),
                "VNPAY", "SUCCEEDED", "idem-123", "TXN-ABCD1234", Instant.now());

        when(paymentRepository.findByIdempotencyKey("idem-123")).thenReturn(Optional.of(existing));

        Payment result = processPaymentUseCase.execute(10L, "cust-1",
                new BigDecimal("50000"), "VNPAY", "idem-123");

        assertEquals(1L, result.getId());
        assertEquals("TXN-ABCD1234", result.getTransactionRef());
        verify(paymentRepository, never()).save(any());
    }
}
