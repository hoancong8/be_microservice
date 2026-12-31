package com.example.orderservice.presentation.controller;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.usecase.ManageMerchantOrderUseCase;
import com.example.orderservice.presentation.dto.request.UpdateOrderStatusRequest;
import com.example.orderservice.presentation.dto.response.OrderResponse;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Hidden
@RestController
@RequestMapping("/internal/orders")
public class InternalOrderController {

    private final ManageMerchantOrderUseCase manageMerchantOrderUseCase;
    private final byte[] internalSecretBytes;

    public InternalOrderController(ManageMerchantOrderUseCase manageMerchantOrderUseCase,
                                 @Value("${internal.service-secret}") String internalSecret) {
        this.manageMerchantOrderUseCase = manageMerchantOrderUseCase;
        this.internalSecretBytes = internalSecret.getBytes(StandardCharsets.UTF_8);
    }

    @RequestMapping(value = "/{id}/status", method = {RequestMethod.POST, RequestMethod.PATCH})
    public OrderResponse syncStatusFromDelivery(
            @PathVariable Long id,
            @RequestHeader(value = "X-Internal-Secret", required = false) String secret,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        if (internalSecretBytes.length == 0 || secret == null || !MessageDigest.isEqual(
                internalSecretBytes, secret.getBytes(StandardCharsets.UTF_8))) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Internal secret không hợp lệ");
        }
        return OrderResponse.from(manageMerchantOrderUseCase.syncDeliveryStatus(id, request.status()));
    }
}
