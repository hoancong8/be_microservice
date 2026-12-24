package com.example.userservice.infrastructure.persistence.adapter;

import com.example.userservice.application.port.output.ShipperProfileRepositoryPort;
import com.example.userservice.domain.model.ShipperProfile;
import com.example.userservice.infrastructure.persistence.entity.ShipperProfileJpaEntity;
import com.example.userservice.infrastructure.persistence.repository.SpringDataShipperProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ShipperProfileRepositoryAdapter implements ShipperProfileRepositoryPort {

    private final SpringDataShipperProfileRepository springDataRepository;

    @Override
    public Optional<ShipperProfile> findById(Long id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<ShipperProfile> findByKeycloakId(String keycloakId) {
        return springDataRepository.findByKeycloakId(keycloakId).map(this::toDomain);
    }

    @Override
    public List<ShipperProfile> findByApprovalStatus(String approvalStatus) {
        return springDataRepository.findByApprovalStatus(approvalStatus).stream().map(this::toDomain).toList();
    }

    @Override
    public ShipperProfile save(ShipperProfile domain) {
        ShipperProfileJpaEntity entity = new ShipperProfileJpaEntity();
        entity.setId(domain.getId());
        entity.setKeycloakId(domain.getKeycloakId());
        entity.setVehicleType(domain.getVehicleType());
        entity.setLicensePlate(domain.getLicensePlate());
        entity.setOnline(domain.isOnline());
        entity.setApprovalStatus(domain.getApprovalStatus());
        entity.setRatingAvg(domain.getRatingAvg());
        return toDomain(springDataRepository.save(entity));
    }

    private ShipperProfile toDomain(ShipperProfileJpaEntity entity) {
        return new ShipperProfile(
                entity.getId(),
                entity.getKeycloakId(),
                entity.getVehicleType(),
                entity.getLicensePlate(),
                entity.isOnline(),
                entity.getApprovalStatus(),
                entity.getRatingAvg()
        );
    }
}
