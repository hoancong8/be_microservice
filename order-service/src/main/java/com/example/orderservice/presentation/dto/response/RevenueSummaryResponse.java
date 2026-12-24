package com.example.orderservice.presentation.dto.response;

import com.example.orderservice.application.usecase.ManageMerchantOrderUseCase;

import java.math.BigDecimal;

public record RevenueSummaryResponse(
        long totalOrders,
        long deliveredOrders,
        long inProgressOrders,
        long cancelledOrders,
        BigDecimal grossRevenue,
        BigDecimal pendingRevenue
) {
    public static RevenueSummaryResponse from(ManageMerchantOrderUseCase.RevenueSummary summary) {
        return new RevenueSummaryResponse(
                summary.totalOrders(),
                summary.deliveredOrders(),
                summary.inProgressOrders(),
                summary.cancelledOrders(),
                summary.grossRevenue(),
                summary.pendingRevenue()
        );
    }
}
