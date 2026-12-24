package com.example.userservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.MerchantProfileRepositoryPort;
import com.example.userservice.domain.model.MerchantProfile;

import java.util.List;

public class ManageMerchantApplicationUseCase {

    private final MerchantProfileRepositoryPort repository;
    private final KeycloakAuthPort keycloakAuth;

    public ManageMerchantApplicationUseCase(MerchantProfileRepositoryPort repository,
                                            KeycloakAuthPort keycloakAuth) {
        this.repository = repository;
        this.keycloakAuth = keycloakAuth;
    }

    public MerchantProfile apply(String keycloakId, String taxCode, String bankName,
                                 String bankAccountNumber, String bankAccountHolder) {
        if (repository.findByKeycloakId(keycloakId).isPresent()) {
            throw new DomainException(DomainErrorType.CONFLICT, "Bạn đã gửi hồ sơ đăng ký người bán rồi");
        }
        return repository.save(MerchantProfile.apply(
                keycloakId, taxCode, bankName, bankAccountNumber, bankAccountHolder
        ));
    }

    public MerchantProfile getMyProfile(String keycloakId) {
        return repository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa có hồ sơ người bán"));
    }

    public List<MerchantProfile> getByStatus(String status) {
        return repository.findByApprovalStatus(status);
    }

    /** Admin duyệt hồ sơ và cấp role MERCHANT trên Keycloak. */
    public MerchantProfile approve(Long profileId) {
        MerchantProfile profile = findById(profileId);
        profile.approve();
        keycloakAuth.assignRealmRole(profile.getKeycloakId(), "MERCHANT");
        return repository.save(profile);
    }

    public MerchantProfile reject(Long profileId) {
        MerchantProfile profile = findById(profileId);
        profile.reject();
        return repository.save(profile);
    }

    private MerchantProfile findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy hồ sơ người bán: " + id));
    }
}
