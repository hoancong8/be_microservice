package com.example.orderservice.presentation.dto.response;

import com.example.orderservice.domain.model.UserVoucher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

public record UserVoucherResponse(
        Long id,
        Long voucherId,
        String voucherCode,
        String title,
        Long storeId,
        String scopeType,
        List<Long> productIds,
        String discountType,
        BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        BigDecimal minOrderAmount,
        String source,
        String status,
        Instant savedAt,
        Instant userStartAt,
        Instant userEndAt,
        Integer usedCount
) {
    public static UserVoucherResponse from(UserVoucher uv) {
        return new UserVoucherResponse(
                uv.getId(),
                uv.getVoucherId(),
                uv.getVoucherCode(),
                uv.getTitle(),
                uv.getStoreId(),
                uv.getScopeType(),
                uv.getProductIds() != null ? uv.getProductIds() : Collections.emptyList(),
                uv.getDiscountType(),
                uv.getDiscountValue(),
                uv.getMaxDiscountAmount(),
                uv.getMinOrderAmount(),
                uv.getSource(),
                uv.getStatus(),
                uv.getSavedAt(),
                uv.getUserStartAt(),
                uv.getUserEndAt(),
                uv.getUsedCount()
        );
    }
}
