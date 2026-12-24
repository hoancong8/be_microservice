package com.example.orderservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserVoucher {
    private Long id;
    private Long voucherId;
    private String voucherCode;
    private String title;
    private Long storeId;
    private String scopeType;
    private List<Long> productIds;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minOrderAmount;
    private String userKeycloakId;
    private String source;
    private String status;
    private Instant savedAt;
    private Instant userStartAt;
    private Instant userEndAt;
    private Integer usedCount;
}
