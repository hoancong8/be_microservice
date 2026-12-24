package com.example.userservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.userservice.application.port.output.KeycloakAuthPort;
import com.example.userservice.application.port.output.ShipperProfileRepositoryPort;
import com.example.userservice.domain.model.ShipperProfile;

import java.util.List;

public class ManageShipperApplicationUseCase {

    private final ShipperProfileRepositoryPort repository;
    private final KeycloakAuthPort keycloakAuth;

    public ManageShipperApplicationUseCase(ShipperProfileRepositoryPort repository,
                                           KeycloakAuthPort keycloakAuth) {
        this.repository = repository;
        this.keycloakAuth = keycloakAuth;
    }

    public ShipperProfile apply(String keycloakId, String vehicleType, String licensePlate) {
        if (repository.findByKeycloakId(keycloakId).isPresent()) {
            throw new DomainException(DomainErrorType.CONFLICT, "Bạn đã gửi hồ sơ đăng ký shipper rồi");
        }
        return repository.save(ShipperProfile.apply(keycloakId, vehicleType, licensePlate));
    }

    public ShipperProfile getMyProfile(String keycloakId) {
        return repository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa có hồ sơ shipper"));
    }

    public List<ShipperProfile> getByStatus(String status) {
        return repository.findByApprovalStatus(status);
    }

    /** Admin duyệt hồ sơ và cấp role SHIPPER trên Keycloak. */
    public ShipperProfile approve(Long profileId) {
        ShipperProfile profile = findById(profileId);
        profile.approve();
        keycloakAuth.assignRealmRole(profile.getKeycloakId(), "SHIPPER");
        return repository.save(profile);
    }

    public ShipperProfile reject(Long profileId) {
        ShipperProfile profile = findById(profileId);
        profile.reject();
        return repository.save(profile);
    }

    private ShipperProfile findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy hồ sơ shipper: " + id));
    }
}
