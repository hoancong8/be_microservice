package com.example.orderservice.application.port.output;

import com.example.orderservice.domain.model.UserVoucher;
import com.example.orderservice.domain.model.Voucher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VoucherRepositoryPort {

    Optional<Voucher> findById(Long id);

    Optional<Voucher> findByCode(String code);

    boolean existsByCode(String code);

    List<Voucher> findByStoreId(Long storeId);

    List<Voucher> findPublicActive(Long storeId, Instant now);

    Voucher save(Voucher voucher);

    boolean tryReserveUsage(Long voucherId);

    boolean tryClaim(Long voucherId);

    long countUserUsages(Long voucherId, String userKeycloakId);

    Optional<UserVoucher> findUserVoucher(Long voucherId, String userKeycloakId);

    List<UserVoucher> findUserVouchers(String userKeycloakId);

    UserVoucher saveUserVoucher(Voucher voucher, String userKeycloakId, String source);

    void recordOrderVoucherUsage(Voucher voucher, Long userVoucherId, String userKeycloakId,
                                 Long orderId, BigDecimal discountAmount);

    void releaseOrderVoucherUsage(Long orderId);
}
