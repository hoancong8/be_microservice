package com.example.orderservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderEventPublisherPort;
import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.application.port.output.VoucherRepositoryPort;
import com.example.orderservice.domain.model.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class ManageMerchantOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final CatalogClientPort catalogClient;
    private final VoucherRepositoryPort voucherRepository;
    private final OrderEventPublisherPort orderEventPublisher;

    public ManageMerchantOrderUseCase(OrderRepositoryPort orderRepository,
                                      CatalogClientPort catalogClient,
                                      VoucherRepositoryPort voucherRepository,
                                      OrderEventPublisherPort orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.catalogClient = catalogClient;
        this.voucherRepository = voucherRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    public List<Order> getMyStoreOrders(String authorizationHeader) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        return orderRepository.findByStoreId(myStore.id());
    }

    public List<Order> getStoreOrders(Long storeId, String authorizationHeader) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        if (!myStore.id().equals(storeId)) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền xem đơn hàng của shop khác");
        }
        return orderRepository.findByStoreId(storeId);
    }

    public Order getOrderDetail(Long orderId, String requesterKeycloakId, boolean isMerchant,
                                boolean isAdmin, String authorizationHeader) {
        Order order = findOrder(orderId);
        if (isAdmin || requesterKeycloakId.equals(order.getKeycloakId())) {
            return order;
        }
        if (isMerchant) {
            CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
            if (myStore.id().equals(order.getStoreId())) {
                return order;
            }
        }
        throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền xem đơn hàng này");
    }

    public Order updateStatus(Long orderId, String status, String authorizationHeader) {
        Order order = findOrder(orderId);
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        order.updateStatusByMerchant(myStore.id(), status);
        Order saved = orderRepository.save(order);
        if ("CANCELLED".equals(saved.getStatus())) {
            voucherRepository.releaseOrderVoucherUsage(saved.getId());
        }
        return saved;
    }

    public Order cancelByCustomer(Long orderId, String requesterKeycloakId) {
        Order order = findOrder(orderId);
        order.cancelByCustomer(requesterKeycloakId);
        Order saved = orderRepository.save(order);
        voucherRepository.releaseOrderVoucherUsage(saved.getId());
        orderEventPublisher.publishOrderUpdated(saved);
        return saved;
    }

    public Order syncDeliveryStatus(Long orderId, String status) {
        Order order = findOrder(orderId);
        order.syncStatusFromDelivery(status);
        Order saved = orderRepository.save(order);
        orderEventPublisher.publishOrderUpdated(saved);
        return saved;
    }

    public RevenueSummary getRevenueSummary(String authorizationHeader, Instant from, Instant to) {
        CatalogClientPort.StoreInfo myStore = catalogClient.fetchMyStore(authorizationHeader);
        List<Order> orders = orderRepository.findByStoreId(myStore.id()).stream()
                .filter(o -> from == null || (o.getCreatedAt() != null && !o.getCreatedAt().isBefore(from)))
                .filter(o -> to == null || (o.getCreatedAt() != null && !o.getCreatedAt().isAfter(to)))
                .toList();

        long delivered = 0;
        long inProgress = 0;
        long cancelled = 0;
        BigDecimal grossRevenue = BigDecimal.ZERO;
        BigDecimal pendingRevenue = BigDecimal.ZERO;

        for (Order order : orders) {
            BigDecimal amount = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
            String st = order.getStatus();
            if ("DELIVERED".equals(st)) {
                delivered++;
                grossRevenue = grossRevenue.add(amount);
            } else if ("CANCELLED".equals(st)) {
                cancelled++;
            } else {
                inProgress++;
                pendingRevenue = pendingRevenue.add(amount);
            }
        }
        return new RevenueSummary(orders.size(), delivered, inProgress, cancelled, grossRevenue, pendingRevenue);
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy đơn hàng: " + orderId));
    }

    public record RevenueSummary(
            long totalOrders,
            long deliveredOrders,
            long inProgressOrders,
            long cancelledOrders,
            BigDecimal grossRevenue,
            BigDecimal pendingRevenue
    ) {
    }
}
