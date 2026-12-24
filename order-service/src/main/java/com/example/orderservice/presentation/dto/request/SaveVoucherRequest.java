package com.example.orderservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SaveVoucherRequest(
        String code,
        @NotBlank(message = "Tên chương trình không được để trống") String title,
        String distributionType,
        @NotBlank(message = "Loại giảm giá không được để trống (FIXED hoặc PERCENT)") String discountType,
        @NotNull(message = "Mức giảm không được để trống") BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        BigDecimal minOrderAmount,
        @NotNull(message = "Tổng lượt sử dụng tối đa không được để trống") Integer maxUsage,
        Integer usageLimitPerUser,
        @NotNull(message = "Thời gian bắt đầu không được để trống") Instant startAt,
        @NotNull(message = "Thời gian kết thúc không được để trống") Instant endAt,
        List<Long> productIds
) {
}
