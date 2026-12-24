package com.example.userservice.application.port.output;

import com.example.userservice.domain.model.MerchantProfile;

import java.util.List;
import java.util.Optional;

public interface MerchantProfileRepositoryPort {
    Optional<MerchantProfile> findById(Long id);
    Optional<MerchantProfile> findByKeycloakId(String keycloakId);
    List<MerchantProfile> findByApprovalStatus(String approvalStatus);
    MerchantProfile save(MerchantProfile profile);
}
