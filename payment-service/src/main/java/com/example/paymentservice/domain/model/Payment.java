package com.example.paymentservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    private Long id;
    private Long orderId;
    private String customerKeycloakId;
    private BigDecimal amount;
    private String method;
    private String status;
    private String idempotencyKey;
    private String transactionRef;
    private Instant createdAt;

    public static Payment initiate(Long orderId, String customerKeycloakId, BigDecimal amount,
                                   String method, String idempotencyKey) {
        String normalizedMethod = method.trim().toUpperCase();
        String initialStatus = "COD".equals(normalizedMethod) ? "PENDING" : "SUCCEEDED";
        String txnRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Payment(null, orderId, customerKeycloakId, amount, normalizedMethod,
                initialStatus, idempotencyKey, txnRef, Instant.now());
    }

    public void refund(String requesterKeycloakId) {
        if (!this.customerKeycloakId.equals(requesterKeycloakId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền hoàn tiền giao dịch này");
        }
        if (!"SUCCEEDED".equals(this.status)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Chỉ hoàn tiền được giao dịch đã thanh toán thành công");
        }
        this.status = "REFUNDED";
    }
}
