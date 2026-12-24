package com.example.orderservice.presentation.dto.response;

import com.example.orderservice.domain.model.Voucher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VoucherResponse(
        Long id,
        String code,
        String title,
        String scopeType,
        List<Long> productIds,
        String voucherGroup,
        String distributionType,
        String issuerType,
        Long storeId,
        String discountType,
        BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        BigDecimal minOrderAmount,
        Integer maxUsage,
        Integer usedCount,
        Integer reservedCount,
        Integer remainingUsage,
        Integer claimedCount,
        Integer usageLimitPerUser,
        Instant startAt,
        Instant endAt,
        boolean active,
        String displayStatus,
        Instant createdAt
) {
    public static VoucherResponse from(Voucher voucher) {
        return new VoucherResponse(
                voucher.getId(),
                voucher.getCode(),
                voucher.getTitle(),
                voucher.getScopeType(),
                voucher.getProductIds(),
                voucher.getVoucherGroup(),
                voucher.getDistributionType(),
                voucher.getIssuerType(),
                voucher.getStoreId(),
                voucher.getDiscountType(),
                voucher.getDiscountValue(),
                voucher.getMaxDiscountAmount(),
                voucher.getMinOrderAmount(),
                voucher.getMaxUsage(),
                voucher.getUsedCount(),
                voucher.getReservedCount(),
                voucher.getRemainingUsage(),
                voucher.getClaimedCount(),
                voucher.getUsageLimitPerUser(),
                voucher.getStartAt(),
                voucher.getEndAt(),
                voucher.isActive(),
                voucher.resolveDisplayStatus(Instant.now()),
                voucher.getCreatedAt()
        );
    }
}
