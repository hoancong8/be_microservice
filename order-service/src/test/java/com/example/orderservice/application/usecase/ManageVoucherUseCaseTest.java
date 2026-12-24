package com.example.orderservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.VoucherRepositoryPort;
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
class ManageVoucherUseCaseTest {

    @Mock
    private VoucherRepositoryPort voucherRepository;
    @Mock
    private CatalogClientPort catalogClient;

    @InjectMocks
    private ManageVoucherUseCase manageVoucherUseCase;

    @Test
    void createForShop_createsProductVoucherForMerchantsStore() {
        Instant start = Instant.now();
        Instant end = start.plus(5, ChronoUnit.DAYS);
        when(catalogClient.fetchMyStore("Bearer tok"))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));
        when(catalogClient.fetchMyProducts("Bearer tok"))
                .thenReturn(List.of(
                        new CatalogClientPort.ProductInfo(1L, 10L, "P1", BigDecimal.TEN, 5, null, true),
                        new CatalogClientPort.ProductInfo(2L, 10L, "P2", BigDecimal.TEN, 5, null, true)
                ));
        when(voucherRepository.existsByCode("LUUCXOI40")).thenReturn(false);
        when(voucherRepository.save(any(Voucher.class))).thenAnswer(inv -> inv.getArgument(0));

        Voucher created = manageVoucherUseCase.createForShop(
                "Bearer tok", "merch-1", "luucxoi40", "voucher0726", "CLAIMABLE",
                "FIXED", new BigDecimal("50000"), null, new BigDecimal("299000"),
                100, 5, start, end, List.of(1L, 2L)
        );

        assertEquals("LUUCXOI40", created.getCode());
        assertEquals(10L, created.getStoreId());
        assertEquals("PRODUCT", created.getScopeType());
        assertEquals(List.of(1L, 2L), created.getProductIds());
    }

    @Test
    void createForShop_rejectsProductOwnedByAnotherStore() {
        Instant start = Instant.now();
        Instant end = start.plus(5, ChronoUnit.DAYS);
        when(catalogClient.fetchMyStore("Bearer tok"))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));
        when(catalogClient.fetchMyProducts("Bearer tok"))
                .thenReturn(List.of(new CatalogClientPort.ProductInfo(1L, 10L, "P1", BigDecimal.TEN, 5, null, true)));

        DomainException ex = assertThrows(DomainException.class, () -> manageVoucherUseCase.createForShop(
                "Bearer tok", "merch-1", "HACK99", "Hack", "CLAIMABLE",
                "FIXED", new BigDecimal("10000"), null, BigDecimal.ZERO,
                10, 1, start, end, List.of(999L)
        ));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(voucherRepository, never()).save(any());
    }

    @Test
    void claimVoucher_rejectsStoreOwnerClaimingOwnVoucher() {
        Instant start = Instant.now();
        Instant end = start.plus(2, ChronoUnit.DAYS);
        Voucher voucher = Voucher.createForShop(10L, "merch-1", "SAVE10", "Sale", "CLAIMABLE",
                "PERCENT", new BigDecimal("10"), new BigDecimal("30000"), BigDecimal.ZERO,
                50, 1, start, end, List.of());
        voucher.setId(7L);

        when(voucherRepository.findById(7L)).thenReturn(Optional.of(voucher));
        when(catalogClient.fetchStoreById(10L))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));

        DomainException ex = assertThrows(DomainException.class,
                () -> manageVoucherUseCase.claimVoucher(7L, "merch-1"));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(voucherRepository, never()).tryClaim(any());
    }

    @Test
    void updateForShop_rejectsOtherStoreWithForbidden() {
        Instant start = Instant.now();
        Instant end = start.plus(2, ChronoUnit.DAYS);
        Voucher existing = Voucher.createForShop(99L, "other", "SAVE10", "Sale", "CLAIMABLE",
                "PERCENT", new BigDecimal("10"), new BigDecimal("30000"), BigDecimal.ZERO,
                50, 1, start, end, List.of());
        existing.setId(7L);

        when(catalogClient.fetchMyStore("Bearer tok"))
                .thenReturn(new CatalogClientPort.StoreInfo(10L, "merch-1", "Shop A", "HN", null, null));
        when(voucherRepository.findById(7L)).thenReturn(Optional.of(existing));

        DomainException ex = assertThrows(DomainException.class, () -> manageVoucherUseCase.updateForShop(
                7L, "Bearer tok", "Hack", "CLAIMABLE", "FIXED", new BigDecimal("1000"), null,
                BigDecimal.ZERO, 10, 1, start, end, List.of()
        ));

        assertEquals(DomainErrorType.FORBIDDEN, ex.getErrorType());
        verify(voucherRepository, never()).save(any());
    }
}
