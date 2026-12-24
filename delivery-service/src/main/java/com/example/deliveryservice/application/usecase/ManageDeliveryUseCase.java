package com.example.deliveryservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.deliveryservice.application.port.output.CatalogClientPort;
import com.example.deliveryservice.application.port.output.DeliveryRepositoryPort;
import com.example.deliveryservice.application.port.output.NotificationRepositoryPort;
import com.example.deliveryservice.application.port.output.OrderClientPort;
import com.example.deliveryservice.domain.model.Delivery;
import com.example.deliveryservice.domain.model.Notification;

import java.util.List;

public class ManageDeliveryUseCase {

    private final DeliveryRepositoryPort deliveryRepository;
    private final NotificationRepositoryPort notificationRepository;
    private final OrderClientPort orderClient;
    private final CatalogClientPort catalogClient;

    public ManageDeliveryUseCase(DeliveryRepositoryPort deliveryRepository,
                                   NotificationRepositoryPort notificationRepository,
                                   OrderClientPort orderClient,
                                   CatalogClientPort catalogClient) {
        this.deliveryRepository = deliveryRepository;
        this.notificationRepository = notificationRepository;
        this.orderClient = orderClient;
        this.catalogClient = catalogClient;
    }

    public Delivery create(Long orderId, String authorizationHeader,
                           String shippingType, String packingProofUrl,
                           String pickupAddressOverride, Double pickupLatOverride, Double pickupLngOverride,
                           String dropoffAddressOverride, Double dropoffLatOverride, Double dropoffLngOverride) {
        if (deliveryRepository.findByOrderId(orderId).isPresent()) {
            throw new DomainException(DomainErrorType.CONFLICT, "Đơn hàng này đã có vận đơn rồi");
        }
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        OrderClientPort.OrderInfo order = orderClient.fetchOrder(orderId, authorizationHeader);

        if (!myStore.id().equals(order.storeId())) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền tạo vận đơn cho đơn hàng của shop khác");
        }
        if ("CANCELLED".equals(order.status())) {
            throw new DomainException(DomainErrorType.CONFLICT, "Đơn hàng đã bị hủy, không thể tạo vận đơn");
        }

        String pickupAddress = firstNonBlank(pickupAddressOverride, myStore.address());
        if (pickupAddress == null) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Cửa hàng chưa cập nhật địa chỉ lấy hàng");
        }
        String dropoffAddress = firstNonBlank(dropoffAddressOverride, order.shippingAddress());
        if (dropoffAddress == null) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Đơn hàng chưa có địa chỉ giao hàng");
        }

        Double pickupLat = pickupLatOverride != null ? pickupLatOverride : myStore.lat();
        Double pickupLng = pickupLngOverride != null ? pickupLngOverride : myStore.lng();
        Double dropoffLat = dropoffLatOverride != null ? dropoffLatOverride : order.shippingLat();
        Double dropoffLng = dropoffLngOverride != null ? dropoffLngOverride : order.shippingLng();

        Delivery saved = deliveryRepository.save(Delivery.create(
                orderId, myStore.id(), order.keycloakId(),
                shippingType, packingProofUrl,
                pickupAddress, pickupLat, pickupLng,
                dropoffAddress, dropoffLat, dropoffLng
        ));
        orderClient.syncOrderStatus(orderId, "READY_TO_SHIP");
        notificationRepository.save(Notification.create(
                order.keycloakId(),
                "Đã tạo vận đơn " + saved.getTrackingCode(),
                "Đơn hàng #" + orderId + " đang chờ shipper nhận. Mã OTP nhận hàng: " + saved.getOtpCode(),
                "DELIVERY"
        ));
        return saved;
    }

    public List<Delivery> getWaiting() {
        return deliveryRepository.findByStatus("WAITING_SHIPPER");
    }

    public List<Delivery> getMyStoreDeliveries(String authorizationHeader) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        return deliveryRepository.findByStoreId(myStore.id());
    }

    public List<Delivery> getStoreDeliveries(Long storeId, String authorizationHeader) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        if (!myStore.id().equals(storeId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền xem vận đơn của shop khác");
        }
        return deliveryRepository.findByStoreId(storeId);
    }

    public List<Delivery> getMyDeliveries(String keycloakId) {
        return deliveryRepository.findByUserOrShipper(keycloakId);
    }

    public Delivery ensureMerchantOwnsDelivery(Long deliveryId, String authorizationHeader) {
        Delivery delivery = findDelivery(deliveryId);
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        if (!myStore.id().equals(delivery.getStoreId())) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền cập nhật vận đơn của shop khác");
        }
        return delivery;
    }

    public Delivery attachPackingProof(Long deliveryId, String authorizationHeader, String proofUrl) {
        Delivery delivery = ensureMerchantOwnsDelivery(deliveryId, authorizationHeader);
        delivery.attachPackingProof(proofUrl);
        return deliveryRepository.save(delivery);
    }

    public Delivery accept(Long deliveryId, String shipperKeycloakId) {
        Delivery delivery = findDelivery(deliveryId);
        delivery.assignShipper(shipperKeycloakId);
        Delivery saved = deliveryRepository.save(delivery);
        notificationRepository.save(Notification.create(
                saved.getCustomerKeycloakId(),
                "Shipper đã nhận đơn",
                "Đơn hàng #" + saved.getOrderId() + " (" + saved.getTrackingCode() + ") đang được shipper tới lấy",
                "DELIVERY"
        ));
        return saved;
    }

    public Delivery pickup(Long deliveryId, String shipperKeycloakId) {
        Delivery delivery = findDelivery(deliveryId);
        delivery.markPickedUp(shipperKeycloakId);
        Delivery saved = deliveryRepository.save(delivery);
        orderClient.syncOrderStatus(saved.getOrderId(), "SHIPPING");
        notificationRepository.save(Notification.create(
                saved.getCustomerKeycloakId(),
                "Đơn hàng đang giao",
                "Shipper đã lấy đơn hàng #" + saved.getOrderId() + " (" + saved.getTrackingCode() + ") và đang giao tới bạn",
                "DELIVERY"
        ));
        return saved;
    }

    public Delivery complete(Long deliveryId, String shipperKeycloakId, String otp) {
        Delivery delivery = findDelivery(deliveryId);
        delivery.completeWithOtp(shipperKeycloakId, otp);
        Delivery saved = deliveryRepository.save(delivery);
        orderClient.syncOrderStatus(saved.getOrderId(), "DELIVERED");
        notificationRepository.save(Notification.create(
                saved.getCustomerKeycloakId(),
                "Giao hàng thành công",
                "Đơn hàng #" + saved.getOrderId() + " đã được giao thành công",
                "DELIVERY"
        ));
        return saved;
    }

    private Delivery findDelivery(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy vận đơn: " + id));
    }

    private String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary;
        }
        return (fallback != null && !fallback.isBlank()) ? fallback : null;
    }
}
