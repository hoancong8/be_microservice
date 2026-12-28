package com.example.orderservice.presentation.controller;

import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.application.usecase.GetMyOrdersUseCase;
import com.example.orderservice.application.usecase.ManageMerchantOrderUseCase;
import com.example.orderservice.presentation.dto.request.CreateOrderRequest;
import com.example.orderservice.presentation.dto.request.UpdateOrderStatusRequest;
import com.example.orderservice.presentation.dto.response.OrderResponse;
import com.example.orderservice.presentation.dto.response.RevenueSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Quản lý đơn hàng của người dùng và cửa hàng")
public class OrderController {

    private final GetMyOrdersUseCase getMyOrdersUseCase;
    private final CreateOrderUseCase createOrderUseCase;
    private final ManageMerchantOrderUseCase manageMerchantOrderUseCase;

    @Operation(summary = "Xem đơn hàng của tôi", description = "Lấy danh sách đơn hàng thuộc tài khoản đang đăng nhập")
    @GetMapping
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        return getMyOrdersUseCase.execute(jwt.getSubject()).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Operation(summary = "Xem đơn hàng của cửa hàng tôi", description = "Yêu cầu role MERCHANT")
    @GetMapping("/merchant")
    @PreAuthorize("hasRole('MERCHANT')")
    public List<OrderResponse> getMyStoreOrders(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return manageMerchantOrderUseCase.getMyStoreOrders(authorizationHeader).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Operation(summary = "Xem thống kê doanh thu cửa hàng tôi", description = "Yêu cầu role MERCHANT; có thể lọc theo from/to (ISO-8601)")
    @GetMapping("/merchant/revenue")
    @PreAuthorize("hasRole('MERCHANT')")
    public RevenueSummaryResponse getMyStoreRevenue(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        return RevenueSummaryResponse.from(
                manageMerchantOrderUseCase.getRevenueSummary(authorizationHeader, from, to)
        );
    }

    @Operation(summary = "Xem đơn hàng theo ID cửa hàng", description = "Yêu cầu role MERCHANT và phải là chủ cửa hàng đó")
    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasRole('MERCHANT')")
    public List<OrderResponse> getStoreOrders(@PathVariable Long storeId,
                                              @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return manageMerchantOrderUseCase.getStoreOrders(storeId, authorizationHeader).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Operation(summary = "Xem chi tiết đơn hàng theo ID", description = "Khách đặt đơn, chủ shop sở hữu đơn hoặc ADMIN")
    @GetMapping("/{id:[0-9]+}")
    public OrderResponse getOrderById(@PathVariable Long id,
                                      @AuthenticationPrincipal Jwt jwt,
                                      Authentication authentication,
                                      @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        boolean isMerchant = hasRole(authentication, "ROLE_MERCHANT");
        boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
        return OrderResponse.from(
                manageMerchantOrderUseCase.getOrderDetail(id, jwt.getSubject(), isMerchant, isAdmin, authorizationHeader)
        );
    }

    @Operation(summary = "Tạo đơn hàng mới", description = "Hỗ trợ items (nhiều sản phẩm cùng 1 shop) hoặc productId + quantity; tự tính giảm giá từ voucherCode nếu có")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request,
                                @AuthenticationPrincipal Jwt jwt) {
        List<CreateOrderUseCase.ItemRequest> items = (request.items() != null && !request.items().isEmpty())
                ? request.items().stream()
                .map(i -> new CreateOrderUseCase.ItemRequest(i.productId(), i.quantity()))
                .toList()
                : (request.productId() != null && request.quantity() != null
                ? List.of(new CreateOrderUseCase.ItemRequest(request.productId(), request.quantity()))
                : List.of());

        return OrderResponse.from(
                createOrderUseCase.execute(
                        jwt.getSubject(),
                        items,
                        request.shippingAddress(),
                        request.shippingPhone(),
                        request.shippingLat(),
                        request.shippingLng(),
                        request.voucherCode()
                )
        );
    }

    @Operation(summary = "Người mua tự hủy đơn hàng đang chờ xác nhận (PENDING)")
    @PostMapping("/{id}/cancel")
    public OrderResponse cancelMyOrder(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return OrderResponse.from(
                manageMerchantOrderUseCase.cancelByCustomer(id, jwt.getSubject())
        );
    }

    @Operation(summary = "Chủ cửa hàng cập nhật trạng thái đơn hàng", description = "Yêu cầu role MERCHANT (CONFIRMED, PREPARING, CANCELLED)")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MERCHANT')")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody UpdateOrderStatusRequest request,
                                      @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return OrderResponse.from(
                manageMerchantOrderUseCase.updateStatus(id, request.status(), authorizationHeader)
        );
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> role.equals(a.getAuthority()));
    }
}
