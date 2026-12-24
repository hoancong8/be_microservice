package com.example.userservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MerchantProfile {
    private Long id;
    private String keycloakId;
    private String taxCode;
    private String bankName;
    private String bankAccountNumber;
    private String bankAccountHolder;
    private String approvalStatus;
    private Instant createdAt;

    public static MerchantProfile apply(String keycloakId, String taxCode, String bankName,
                                        String bankAccountNumber, String bankAccountHolder) {
        return new MerchantProfile(null, keycloakId, taxCode, bankName,
                bankAccountNumber, bankAccountHolder, "PENDING", Instant.now());
    }

    public void approve() {
        ensurePending();
        this.approvalStatus = "APPROVED";
    }

    public void reject() {
        ensurePending();
        this.approvalStatus = "REJECTED";
    }

    private void ensurePending() {
        if (!"PENDING".equals(this.approvalStatus)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Hồ sơ người bán đã được xử lý trước đó");
        }
    }
}
