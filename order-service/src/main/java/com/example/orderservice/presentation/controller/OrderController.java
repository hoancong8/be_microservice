package com.example.orderservice.presentation.controller;

import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.application.usecase.GetMyOrdersUseCase;
import com.example.orderservice.presentation.dto.request.CreateOrderRequest;
import com.example.orderservice.presentation.dto.response.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Quản lý đơn hàng của người dùng")
public class OrderController {

    private final GetMyOrdersUseCase getMyOrdersUseCase;
    private final CreateOrderUseCase createOrderUseCase;

    @Operation(summary = "Xem đơn hàng của tôi", description = "Lấy danh sách đơn hàng thuộc tài khoản đang đăng nhập")
    @GetMapping
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        return getMyOrdersUseCase.execute(jwt.getSubject()).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Operation(summary = "Tạo đơn hàng mới", description = "Kiểm tra tồn kho và lưu snapshot tên/giá từ catalog-service")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request,
                                @AuthenticationPrincipal Jwt jwt) {
        return OrderResponse.from(
                createOrderUseCase.execute(jwt.getSubject(), request.productId(), request.quantity())
        );
    }
}
