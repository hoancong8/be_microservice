package com.example.userservice.application.port.output;

import com.example.userservice.domain.model.ShipperProfile;

import java.util.List;
import java.util.Optional;

public interface ShipperProfileRepositoryPort {
    Optional<ShipperProfile> findById(Long id);
    Optional<ShipperProfile> findByKeycloakId(String keycloakId);
    List<ShipperProfile> findByApprovalStatus(String approvalStatus);
    ShipperProfile save(ShipperProfile profile);
}
