package com.example.deliveryservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.deliveryservice.application.port.output.CatalogClientPort;
import com.example.deliveryservice.application.port.output.DeliveryRepositoryPort;
import com.example.deliveryservice.application.port.output.NotificationRepositoryPort;
import com.example.deliveryservice.application.port.output.OrderClientPort;
import com.example.deliveryservice.domain.model.Delivery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManageDeliveryUseCaseTest {

    @Mock
    private DeliveryRepositoryPort deliveryRepository;
    @Mock
    private NotificationRepositoryPort notificationRepository;
    @Mock
    private OrderClientPort orderClient;
    @Mock
    private CatalogClientPort catalogClient;

    @InjectMocks
    private ManageDeliveryUseCase manageDeliveryUseCase;

    @Test
    void complete_rejectsInvalidOtp() {
        Delivery delivery = new Delivery(1L, "DLV-TEST1234", 100L, 1L, "cust-1", "shipper-1",
                "STANDARD", "Kho A", null, null, "Nha B", null, null,
                "654321", null, "PICKED_UP", Instant.now(), null);

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));

        DomainException ex = assertThrows(DomainException.class,
                () -> manageDeliveryUseCase.complete(1L, "shipper-1", "000000"));

        assertEquals(DomainErrorType.BAD_REQUEST, ex.getErrorType());
        verify(deliveryRepository, never()).save(any());
        verify(notificationRepository, never()).save(any());
        verify(orderClient, never()).syncOrderStatus(any(), any());
    }

    @Test
    void create_resolvesAddressesGeneratesTrackingAndSyncsOrder() {
        when(deliveryRepository.findByOrderId(100L)).thenReturn(Optional.empty());
        when(catalogClient.fetchMyStore("Bearer tok"))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "10 Nguyen Hue", 10.7, 106.7));
        when(orderClient.fetchOrder(100L, "Bearer tok"))
                .thenReturn(new OrderClientPort.OrderInfo(100L, 10L, "cust-1", "20 Le Loi", 10.8, 106.6, "PREPARING"));
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(inv -> inv.getArgument(0));

        Delivery created = manageDeliveryUseCase.create(100L, "Bearer tok",
                "INSTANT", null,
                null, null, null, null, null, null);

        assertEquals(10L, created.getStoreId());
        assertEquals("INSTANT", created.getShippingType());
        assertNotNull(created.getTrackingCode());
        assertEquals("10 Nguyen Hue", created.getPickupAddress());
        assertEquals("20 Le Loi", created.getDropoffAddress());
        assertEquals("WAITING_SHIPPER", created.getStatus());
        verify(orderClient).syncOrderStatus(100L, "READY_TO_SHIP");
        verify(notificationRepository).save(any());
    }

    @Test
    void pickup_transitionsToPickedUpAndSyncsShippingOrder() {
        Delivery delivery = new Delivery(1L, "DLV-TEST1234", 100L, 10L, "cust-1", "shipper-1",
                "STANDARD", "Kho A", null, null, "Nha B", null, null,
                "654321", null, "ASSIGNED", Instant.now(), null);

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(inv -> inv.getArgument(0));

        Delivery picked = manageDeliveryUseCase.pickup(1L, "shipper-1");

        assertEquals("PICKED_UP", picked.getStatus());
        verify(orderClient).syncOrderStatus(100L, "SHIPPING");
        verify(notificationRepository).save(any());
    }

    @Test
    void create_rejectsOrderOwnedByAnotherStore() {
        when(deliveryRepository.findByOrderId(100L)).thenReturn(Optional.empty());
        when(catalogClient.fetchMyStore("Bearer tok"))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "10 Nguyen Hue", null, null));
        when(orderClient.fetchOrder(100L, "Bearer tok"))
                .thenReturn(new OrderClientPort.OrderInfo(100L, 99L, "cust-1", "20 Le Loi", null, null, "CONFIRMED"));

        DomainException ex = assertThrows(DomainException.class,
                () -> manageDeliveryUseCase.create(100L, "Bearer tok",
                        null, null, null, null, null, null, null, null));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(deliveryRepository, never()).save(any());
    }
}
