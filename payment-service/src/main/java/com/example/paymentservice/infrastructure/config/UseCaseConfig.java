package com.example.paymentservice.infrastructure.config;

import com.example.paymentservice.application.port.output.PaymentRepositoryPort;
import com.example.paymentservice.application.usecase.GetMyPaymentsUseCase;
import com.example.paymentservice.application.usecase.ProcessPaymentUseCase;
import com.example.paymentservice.application.usecase.RefundPaymentUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public ProcessPaymentUseCase processPaymentUseCase(PaymentRepositoryPort paymentRepository) {
        return new ProcessPaymentUseCase(paymentRepository);
    }

    @Bean
    public RefundPaymentUseCase refundPaymentUseCase(PaymentRepositoryPort paymentRepository) {
        return new RefundPaymentUseCase(paymentRepository);
    }

    @Bean
    public GetMyPaymentsUseCase getMyPaymentsUseCase(PaymentRepositoryPort paymentRepository) {
        return new GetMyPaymentsUseCase(paymentRepository);
    }
}
