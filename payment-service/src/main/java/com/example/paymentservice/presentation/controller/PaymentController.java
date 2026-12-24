package com.example.paymentservice.presentation.controller;

import com.example.paymentservice.application.usecase.GetMyPaymentsUseCase;
import com.example.paymentservice.application.usecase.ProcessPaymentUseCase;
import com.example.paymentservice.application.usecase.RefundPaymentUseCase;
import com.example.paymentservice.presentation.dto.request.CreatePaymentRequest;
import com.example.paymentservice.presentation.dto.response.PaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Thanh toán đơn hàng (hỗ trợ Idempotency Key) và hoàn tiền")
public class PaymentController {

    private final ProcessPaymentUseCase processPaymentUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final GetMyPaymentsUseCase getMyPaymentsUseCase;

    @Operation(summary = "Xem lịch sử thanh toán của tôi")
    @GetMapping
    public List<PaymentResponse> getMyPayments(@AuthenticationPrincipal Jwt jwt) {
        return getMyPaymentsUseCase.execute(jwt.getSubject()).stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Operation(summary = "Thanh toán đơn hàng", description = "Gửi cùng idempotencyKey sẽ trả về giao dịch cũ, không trừ tiền 2 lần")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody CreatePaymentRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return PaymentResponse.from(
                processPaymentUseCase.execute(
                        request.orderId(),
                        jwt.getSubject(),
                        request.amount(),
                        request.method(),
                        request.idempotencyKey()
                )
        );
    }

    @Operation(summary = "Hoàn tiền giao dịch")
    @PostMapping("/{id}/refund")
    public PaymentResponse refund(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return PaymentResponse.from(refundPaymentUseCase.execute(id, jwt.getSubject()));
    }
}
