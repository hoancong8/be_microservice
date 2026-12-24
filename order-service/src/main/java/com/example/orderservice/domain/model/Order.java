package com.example.orderservice.domain.model;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private static final Set<String> MERCHANT_ALLOWED_STATUSES = Set.of("CONFIRMED", "PREPARING", "CANCELLED");
    private static final Set<String> DELIVERY_ALLOWED_STATUSES = Set.of("READY_TO_SHIP", "SHIPPING", "DELIVERED");
    private static final Set<String> TERMINAL_STATUSES = Set.of("CANCELLED", "DELIVERED");

    private Long id;
    private String orderCode;
    private String keycloakId;
    private Long storeId;
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotalAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String appliedVoucherCode;
    private String shippingAddress;
    private String shippingPhone;
    private Double shippingLat;
    private Double shippingLng;
    private String status;
    private Instant createdAt;
    private List<OrderItem> items;

    public static Order createPending(String keycloakId, Long storeId, List<OrderItem> items,
                                      BigDecimal discountAmount, String appliedVoucherCode,
                                      String shippingAddress, String shippingPhone,
                                      Double shippingLat, Double shippingLng) {
        if (items == null || items.isEmpty()) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Đơn hàng phải có ít nhất 1 sản phẩm");
        }
        OrderItem first = items.get(0);
        String summaryName = items.size() == 1
                ? first.getProductName()
                : first.getProductName() + " (+" + (items.size() - 1) + " sản phẩm)";
        int totalQty = items.stream().mapToInt(OrderItem::getQuantity).sum();
        BigDecimal subtotal = items.stream()
                .map(OrderItem::lineSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO);

        return new Order(null, null, keycloakId, storeId,
                first.getProductId(), summaryName, first.getUnitPrice(), totalQty,
                subtotal, discount, total, appliedVoucherCode,
                shippingAddress, shippingPhone, shippingLat, shippingLng, "PENDING", null, List.copyOf(items));
    }

    public void updateStatusByMerchant(Long merchantStoreId, String rawStatus) {
        if (this.storeId == null || !this.storeId.equals(merchantStoreId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền thao tác đơn hàng của shop khác");
        }
        if (TERMINAL_STATUSES.contains(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Không thể cập nhật đơn hàng đã hoàn tất hoặc đã hủy");
        }
        String normalized = rawStatus == null ? "" : rawStatus.trim().toUpperCase();
        if (!MERCHANT_ALLOWED_STATUSES.contains(normalized)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST,
                    "Trạng thái không hợp lệ. Chỉ chấp nhận: CONFIRMED, PREPARING, CANCELLED");
        }
        this.status = normalized;
    }

    public void cancelByCustomer(String requesterKeycloakId) {
        if (!this.keycloakId.equals(requesterKeycloakId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền hủy đơn hàng của người khác");
        }
        if (!"PENDING".equals(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT,
                    "Chỉ có thể hủy đơn hàng khi đang chờ xác nhận (PENDING)");
        }
        this.status = "CANCELLED";
    }

    public void syncStatusFromDelivery(String rawStatus) {
        if ("CANCELLED".equals(this.status)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Đơn hàng đã bị hủy, không thể giao");
        }
        String normalized = rawStatus == null ? "" : rawStatus.trim().toUpperCase();
        if (!DELIVERY_ALLOWED_STATUSES.contains(normalized)) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Trạng thái đồng bộ giao hàng không hợp lệ");
        }
        this.status = normalized;
    }
}
