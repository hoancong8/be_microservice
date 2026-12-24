package com.example.deliveryservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> ALLOWED_SHIPPING_TYPES = Set.of("INSTANT", "STANDARD");

    private Long id;
    private String trackingCode;
    private Long orderId;
    private Long storeId;
    private String customerKeycloakId;
    private String shipperKeycloakId;
    private String shippingType;
    private String pickupAddress;
    private Double pickupLat;
    private Double pickupLng;
    private String dropoffAddress;
    private Double dropoffLat;
    private Double dropoffLng;
    private String otpCode;
    private String packingProofUrl;
    private String status;
    private Instant assignedAt;
    private Instant deliveredAt;

    public static Delivery create(Long orderId, Long storeId, String customerKeycloakId,
                                  String shippingType, String packingProofUrl,
                                  String pickupAddress, Double pickupLat, Double pickupLng,
                                  String dropoffAddress, Double dropoffLat, Double dropoffLng) {
        String normalizedType = (shippingType == null || shippingType.isBlank())
                ? "STANDARD"
                : shippingType.trim().toUpperCase();
        if (!ALLOWED_SHIPPING_TYPES.contains(normalizedType)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST,
                    "Loại giao hàng không hợp lệ. Chỉ chấp nhận: INSTANT, STANDARD");
        }
        String trackingCode = "DLV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        return new Delivery(null, trackingCode, orderId, storeId, customerKeycloakId, null,
                normalizedType, pickupAddress, pickupLat, pickupLng,
                dropoffAddress, dropoffLat, dropoffLng,
                otp, packingProofUrl, "WAITING_SHIPPER", null, null);
    }

    public void assignShipper(String shipperKeycloakId) {
        if (!"WAITING_SHIPPER".equals(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Đơn giao hàng này đã có shipper nhận rồi");
        }
        this.shipperKeycloakId = shipperKeycloakId;
        this.status = "ASSIGNED";
        this.assignedAt = Instant.now();
    }

    public void markPickedUp(String shipperKeycloakId) {
        ensureAssignedShipper(shipperKeycloakId);
        if (!"ASSIGNED".equals(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Chỉ có thể xác nhận lấy hàng khi vận đơn đang ở trạng thái ASSIGNED");
        }
        this.status = "PICKED_UP";
    }

    public void completeWithOtp(String shipperKeycloakId, String otp) {
        ensureAssignedShipper(shipperKeycloakId);
        if ("DELIVERED".equals(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Đơn hàng đã được giao trước đó");
        }
        if (!"ASSIGNED".equals(this.status) && !"PICKED_UP".equals(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Trạng thái vận đơn chưa sẵn sàng để hoàn tất giao");
        }
        if (!this.otpCode.equals(otp)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Mã OTP xác nhận giao hàng không đúng");
        }
        this.status = "DELIVERED";
        this.deliveredAt = Instant.now();
    }

    public void attachPackingProof(String proofUrl) {
        if (proofUrl == null || proofUrl.isBlank()) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Đường dẫn bằng chứng đóng gói không được để trống");
        }
        this.packingProofUrl = proofUrl.trim();
    }

    private void ensureAssignedShipper(String shipperKeycloakId) {
        if (!shipperKeycloakId.equals(this.shipperKeycloakId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không phải shipper phụ trách đơn này");
        }
    }
}
