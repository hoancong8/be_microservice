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
import com.example.orderservice.domain.model.Voucher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    @Mock
    private OrderRepositoryPort orderRepository;
    @Mock
    private CatalogClientPort catalogClient;
    @Mock
    private VoucherRepositoryPort voucherRepository;
    @Mock
    private CartRepositoryPort cartRepository;
    @Mock
    private OrderEventPublisherPort orderEventPublisher;

    @InjectMocks
    private CreateOrderUseCase createOrderUseCase;

    @Test
    void execute_rejectsWhenStockInsufficient() {
        when(catalogClient.fetchProduct(1L))
                .thenReturn(new CatalogClientPort.ProductInfo(1L, 10L, "iPhone 16", new BigDecimal("25000000"), 1, null, true));

        DomainException ex = assertThrows(DomainException.class,
                () -> createOrderUseCase.execute("customer-1",
                        List.of(new CreateOrderUseCase.ItemRequest(1L, 3)),
                        "Ha Noi", "0900000000", null, null, null));

        assertEquals(DomainErrorType.BAD_REQUEST, ex.getErrorType());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void execute_rejectsSelfPurchaseByStoreOwner() {
        when(catalogClient.fetchProduct(1L))
                .thenReturn(new CatalogClientPort.ProductInfo(1L, 10L, "Ao", new BigDecimal("150000"), 10, null, true));
        when(catalogClient.fetchStoreById(10L))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));

        DomainException ex = assertThrows(DomainException.class,
                () -> createOrderUseCase.execute("merch-1",
                        List.of(new CreateOrderUseCase.ItemRequest(1L, 1)),
                        "Ha Noi", "0900", null, null, null));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void execute_multiItemCheckoutAppliesProductVoucherOnlyToEligibleItemAndClearsCart() {
        Instant now = Instant.now();
        Voucher voucher = new Voucher(5L, "LUUCXOI40", "Giam 50k", "SHOP", "CLAIMABLE", "SHOP",
                10L, "merch-1", "FIXED", new BigDecimal("50000"), null, new BigDecimal("200000"),
                100, 0, 0, 100, 0, 5,
                now.minus(1, ChronoUnit.HOURS), now.plus(1, ChronoUnit.DAYS), true, List.of(1L), 0L, now);

        when(catalogClient.fetchProduct(1L))
                .thenReturn(new CatalogClientPort.ProductInfo(1L, 10L, "Ao", new BigDecimal("150000"), 10, null, true));
        when(catalogClient.fetchProduct(2L))
                .thenReturn(new CatalogClientPort.ProductInfo(2L, 10L, "Quan", new BigDecimal("100000"), 10, null, true));
        when(catalogClient.fetchStoreById(10L))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));
        when(voucherRepository.findByCode("LUUCXOI40")).thenReturn(Optional.of(voucher));
        when(voucherRepository.countUserUsages(5L, "customer-1")).thenReturn(0L);
        when(voucherRepository.tryReserveUsage(5L)).thenReturn(true);
        when(voucherRepository.findUserVoucher(5L, "customer-1")).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(88L);
            return o;
        });

        Order created = createOrderUseCase.execute("customer-1",
                List.of(new CreateOrderUseCase.ItemRequest(1L, 2), new CreateOrderUseCase.ItemRequest(2L, 1)),
                "Ha Noi", "0900", null, null, "luucxoi40");

        assertEquals(2, created.getItems().size());
        assertEquals(3, created.getQuantity());
        assertEquals(new BigDecimal("400000"), created.getSubtotalAmount());
        assertEquals(new BigDecimal("50000"), created.getDiscountAmount());
        assertEquals(new BigDecimal("350000"), created.getTotalAmount());
        assertEquals("LUUCXOI40", created.getAppliedVoucherCode());
        verify(voucherRepository).recordOrderVoucherUsage(voucher, null, "customer-1", 88L, new BigDecimal("50000"));
        verify(cartRepository).deleteByKeycloakIdAndProductIdIn("customer-1", List.of(1L, 2L));
        verify(orderEventPublisher).publishOrderCreated(created);
    }

    @Test
    void cancelByCustomer_cancelsPendingOrderAndReleasesVoucher() {
        OrderItem item = new OrderItem(1L, 1L, "Laptop", new BigDecimal("1000"), 2);
        Order order = Order.createPending("cust-1", 10L, List.of(item),
                BigDecimal.ZERO, "SAVE10", "Ha Noi", "0900", null, null);
        order.setId(5L);
        ManageMerchantOrderUseCase merchantOrderUseCase =
                new ManageMerchantOrderUseCase(orderRepository, catalogClient, voucherRepository, orderEventPublisher);

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order cancelled = merchantOrderUseCase.cancelByCustomer(5L, "cust-1");

        assertEquals("CANCELLED", cancelled.getStatus());
        verify(voucherRepository).releaseOrderVoucherUsage(5L);
        verify(orderEventPublisher).publishOrderUpdated(cancelled);
    }

    @Test
    void updateStatus_rejectsDifferentStoreMerchant() {
        OrderItem item = new OrderItem(1L, 1L, "Laptop", new BigDecimal("1000"), 2);
        Order order = Order.createPending("cust-1", 10L, List.of(item),
                BigDecimal.ZERO, null, "Ha Noi", "0900", null, null);
        order.setId(5L);
        ManageMerchantOrderUseCase merchantOrderUseCase =
                new ManageMerchantOrderUseCase(orderRepository, catalogClient, voucherRepository, orderEventPublisher);

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(catalogClient.fetchMyStore("Bearer token"))
                .thenReturn(new CatalogClientPort.StoreInfo(99L, "other-merchant", "Shop B", "HCM", null, null));

        DomainException ex = assertThrows(DomainException.class,
                () -> merchantOrderUseCase.updateStatus(5L, "CONFIRMED", "Bearer token"));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getRevenueSummary_totalsDeliveredAndInProgressOrders() {
        Order delivered = Order.createPending("cust-1", 10L,
                List.of(new OrderItem(1L, 1L, "Laptop", new BigDecimal("1000"), 2)),
                BigDecimal.ZERO, null, "HN", "0900", null, null);
        delivered.setStatus("DELIVERED");
        Order shipping = Order.createPending("cust-2", 10L,
                List.of(new OrderItem(2L, 2L, "Mouse", new BigDecimal("200"), 1)),
                BigDecimal.ZERO, null, "HN", "0901", null, null);
        shipping.setStatus("SHIPPING");
        Order cancelled = Order.createPending("cust-3", 10L,
                List.of(new OrderItem(3L, 3L, "Pad", new BigDecimal("100"), 1)),
                BigDecimal.ZERO, null, "HN", "0902", null, null);
        cancelled.setStatus("CANCELLED");

        ManageMerchantOrderUseCase merchantOrderUseCase =
                new ManageMerchantOrderUseCase(orderRepository, catalogClient, voucherRepository, orderEventPublisher);
        when(catalogClient.fetchMyStore("Bearer token"))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));
        when(orderRepository.findByStoreId(10L)).thenReturn(List.of(delivered, shipping, cancelled));

        ManageMerchantOrderUseCase.RevenueSummary summary =
                merchantOrderUseCase.getRevenueSummary("Bearer token", null, null);

        assertEquals(3, summary.totalOrders());
        assertEquals(1, summary.deliveredOrders());
        assertEquals(1, summary.inProgressOrders());
        assertEquals(1, summary.cancelledOrders());
        assertEquals(new BigDecimal("2000"), summary.grossRevenue());
        assertEquals(new BigDecimal("200"), summary.pendingRevenue());
    }
}
