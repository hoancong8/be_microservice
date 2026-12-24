package com.example.orderservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.port.output.CartRepositoryPort;
import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderEventPublisherPort;
import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.application.port.output.VoucherRepositoryPort;
import com.example.orderservice.domain.model.Order;
import com.example.orderservice.domain.model.OrderItem;
import com.example.orderservice.domain.model.UserVoucher;
import com.example.orderservice.domain.model.Voucher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public class CreateOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final CatalogClientPort catalogClient;
    private final VoucherRepositoryPort voucherRepository;
    private final CartRepositoryPort cartRepository;
    private final OrderEventPublisherPort orderEventPublisher;

    public CreateOrderUseCase(OrderRepositoryPort orderRepository,
                              CatalogClientPort catalogClient,
                              VoucherRepositoryPort voucherRepository,
                              CartRepositoryPort cartRepository,
                              OrderEventPublisherPort orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.catalogClient = catalogClient;
        this.voucherRepository = voucherRepository;
        this.cartRepository = cartRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    public Order execute(String keycloakId, List<ItemRequest> rawItems,
                         String shippingAddress, String shippingPhone,
                         Double shippingLat, Double shippingLng, String voucherCode) {
        Map<Long, Integer> mergedQuantities = mergeItems(rawItems);
        List<OrderItem> orderItems = new ArrayList<>();
        Map<Long, BigDecimal> itemSubtotalsByProductId = new LinkedHashMap<>();
        Long storeId = null;

        for (Map.Entry<Long, Integer> entry : mergedQuantities.entrySet()) {
            CatalogClientPort.ProductInfo product = catalogClient.fetchProduct(entry.getKey());
            if (Boolean.FALSE.equals(product.isActive())) {
                throw new DomainException(DomainErrorType.BAD_REQUEST,
                        "Sản phẩm '" + product.name() + "' hiện đã ngừng bán");
            }
            if (product.stock() < entry.getValue()) {
                throw new DomainException(DomainErrorType.BAD_REQUEST,
                        "Sản phẩm '" + product.name() + "' không đủ tồn kho");
            }
            if (storeId == null) {
                storeId = product.storeId();
            } else if (!storeId.equals(product.storeId())) {
                throw new DomainException(DomainErrorType.BAD_REQUEST,
                        "Mỗi đơn hàng chỉ hỗ trợ các sản phẩm trong cùng 1 cửa hàng");
            }

            OrderItem item = new OrderItem(null, product.id(), product.name(), product.price(), entry.getValue());
            orderItems.add(item);
            itemSubtotalsByProductId.put(product.id(), item.lineSubtotal());
        }

        CatalogClientPort.StoreInfo store = catalogClient.fetchStoreById(storeId);
        if (keycloakId.equals(store.ownerKeycloakId())) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Chủ cửa hàng không thể tự đặt hàng của chính mình");
        }

        BigDecimal subtotal = orderItems.stream()
                .map(OrderItem::lineSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discountAmount = BigDecimal.ZERO;
        Voucher appliedVoucher = null;
        Long userVoucherId = null;

        if (voucherCode != null && !voucherCode.isBlank()) {
            String normalizedCode = voucherCode.trim().toUpperCase();
            appliedVoucher = voucherRepository.findByCode(normalizedCode)
                    .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND,
                            "Không tìm thấy mã giảm giá: " + normalizedCode));

            long usedByUser = voucherRepository.countUserUsages(appliedVoucher.getId(), keycloakId);
            discountAmount = appliedVoucher.calculateDiscountForOrder(
                    subtotal, storeId, itemSubtotalsByProductId, usedByUser, Instant.now()
            );
            if (!voucherRepository.tryReserveUsage(appliedVoucher.getId())) {
                throw new DomainException(DomainErrorType.CONFLICT, "Mã giảm giá đã hết lượt sử dụng");
            }
            userVoucherId = voucherRepository.findUserVoucher(appliedVoucher.getId(), keycloakId)
                    .map(UserVoucher::getId)
                    .orElse(null);
        }

        Order order = Order.createPending(
                keycloakId,
                storeId,
                orderItems,
                discountAmount,
                appliedVoucher != null ? appliedVoucher.getCode() : null,
                shippingAddress,
                shippingPhone,
                shippingLat,
                shippingLng
        );
        Order savedOrder = orderRepository.save(order);

        if (appliedVoucher != null) {
            voucherRepository.recordOrderVoucherUsage(
                    appliedVoucher, userVoucherId, keycloakId, savedOrder.getId(), discountAmount
            );
        }
        cartRepository.deleteByKeycloakIdAndProductIdIn(keycloakId, new ArrayList<>(mergedQuantities.keySet()));
        orderEventPublisher.publishOrderCreated(savedOrder);
        return savedOrder;
    }

    private Map<Long, Integer> mergeItems(List<ItemRequest> rawItems) {
        if (rawItems == null || rawItems.isEmpty()) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Vui lòng chọn ít nhất 1 sản phẩm");
        }
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (ItemRequest item : rawItems) {
            if (item == null || item.productId() == null || item.quantity() == null || item.quantity() <= 0) {
                throw new DomainException(DomainErrorType.BAD_REQUEST, "Thông tin sản phẩm và số lượng không hợp lệ");
            }
            merged.merge(item.productId(), item.quantity(), Integer::sum);
        }
        return merged;
    }

    public record ItemRequest(Long productId, Integer quantity) {
    }
}
