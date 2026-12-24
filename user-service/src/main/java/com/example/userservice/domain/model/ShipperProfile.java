package com.example.userservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShipperProfile {
    private Long id;
    private String keycloakId;
    private String vehicleType;
    private String licensePlate;
    private boolean isOnline;
    private String approvalStatus;
    private Double ratingAvg;

    public static ShipperProfile apply(String keycloakId, String vehicleType, String licensePlate) {
        return new ShipperProfile(null, keycloakId, vehicleType, licensePlate, false, "PENDING", 5.0);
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
            throw new DomainException(DomainErrorType.CONFLICT, "Hồ sơ shipper đã được xử lý trước đó");
        }
    }
}
