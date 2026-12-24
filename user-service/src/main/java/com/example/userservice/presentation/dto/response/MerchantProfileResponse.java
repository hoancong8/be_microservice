package com.example.userservice.presentation.dto.response;

import com.example.userservice.domain.model.MerchantProfile;

import java.time.Instant;

public record MerchantProfileResponse(
        Long id,
        String keycloakId,
        String taxCode,
        String bankName,
        String bankAccountNumber,
        String bankAccountHolder,
        String approvalStatus,
        Instant createdAt
) {
    public static MerchantProfileResponse from(MerchantProfile profile) {
        return new MerchantProfileResponse(
                profile.getId(),
                profile.getKeycloakId(),
                profile.getTaxCode(),
                profile.getBankName(),
                profile.getBankAccountNumber(),
                profile.getBankAccountHolder(),
                profile.getApprovalStatus(),
                profile.getCreatedAt()
        );
    }
}
