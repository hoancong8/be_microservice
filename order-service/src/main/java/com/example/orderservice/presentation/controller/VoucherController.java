package com.example.orderservice.presentation.controller;

import com.example.orderservice.application.usecase.ManageVoucherUseCase;
import com.example.orderservice.presentation.dto.request.SaveVoucherRequest;
import com.example.orderservice.presentation.dto.request.UpdateVoucherStatusRequest;
import com.example.orderservice.presentation.dto.response.UserVoucherResponse;
import com.example.orderservice.presentation.dto.response.VoucherResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vouchers")
@RequiredArgsConstructor
@Tag(name = "Vouchers", description = "Tạo, quản lý mã giảm giá của cửa hàng và lưu/xem ví voucher người dùng")
public class VoucherController {

    private final ManageVoucherUseCase manageVoucherUseCase;

    @Operation(summary = "Chủ cửa hàng tạo voucher mới", description = "Yêu cầu role MERCHANT; để trống productIds = Voucher toàn Shop, truyền productIds = Voucher cho Sản phẩm")
    @PostMapping("/merchant")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MERCHANT')")
    public VoucherResponse createForShop(@Valid @RequestBody SaveVoucherRequest request,
                                         @AuthenticationPrincipal Jwt jwt,
                                         @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return VoucherResponse.from(manageVoucherUseCase.createForShop(
                authorizationHeader,
                jwt.getSubject(),
                request.code(),
                request.title(),
                request.distributionType(),
                request.discountType(),
                request.discountValue(),
                request.maxDiscountAmount(),
                request.minOrderAmount(),
                request.maxUsage(),
                request.usageLimitPerUser(),
                request.startAt(),
                request.endAt(),
                request.productIds()
        ));
    }

    @Operation(summary = "Xem danh sách mã giảm giá của cửa hàng tôi", description = "Yêu cầu role MERCHANT; lọc tab=ACTIVE hoặc ENDED")
    @GetMapping("/merchant")
    @PreAuthorize("hasRole('MERCHANT')")
    public List<VoucherResponse> getMyStoreVouchers(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @RequestParam(required = false) String tab) {
        return manageVoucherUseCase.getMyStoreVouchers(authorizationHeader, tab).stream()
                .map(VoucherResponse::from)
                .toList();
    }

    @Operation(summary = "Xem chi tiết 1 voucher của cửa hàng tôi", description = "Yêu cầu role MERCHANT")
    @GetMapping("/merchant/{id}")
    @PreAuthorize("hasRole('MERCHANT')")
    public VoucherResponse getMyStoreVoucher(@PathVariable Long id,
                                             @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return VoucherResponse.from(manageVoucherUseCase.getMyStoreVoucher(id, authorizationHeader));
    }

    @Operation(summary = "Chỉnh sửa voucher của cửa hàng tôi", description = "Yêu cầu role MERCHANT")
    @PutMapping("/merchant/{id}")
    @PreAuthorize("hasRole('MERCHANT')")
    public VoucherResponse updateForShop(@PathVariable Long id,
                                         @Valid @RequestBody SaveVoucherRequest request,
                                         @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return VoucherResponse.from(manageVoucherUseCase.updateForShop(
                id,
                authorizationHeader,
                request.title(),
                request.distributionType(),
                request.discountType(),
                request.discountValue(),
                request.maxDiscountAmount(),
                request.minOrderAmount(),
                request.maxUsage(),
                request.usageLimitPerUser(),
                request.startAt(),
                request.endAt(),
                request.productIds()
        ));
    }

    @Operation(summary = "Kết thúc nhanh voucher đang diễn ra", description = "Yêu cầu role MERCHANT")
    @PostMapping("/merchant/{id}/end")
    @PreAuthorize("hasRole('MERCHANT')")
    public VoucherResponse endNow(@PathVariable Long id,
                                  @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return VoucherResponse.from(manageVoucherUseCase.endForShop(id, authorizationHeader));
    }

    @Operation(summary = "Bật hoặc tạm ngưng voucher", description = "Yêu cầu role MERCHANT")
    @PatchMapping("/merchant/{id}/status")
    @PreAuthorize("hasRole('MERCHANT')")
    public VoucherResponse updateStatus(@PathVariable Long id,
                                        @Valid @RequestBody UpdateVoucherStatusRequest request,
                                        @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return VoucherResponse.from(manageVoucherUseCase.updateStatusForShop(id, authorizationHeader, request.active()));
    }

    @Operation(summary = "Xem danh sách voucher công khai", description = "Công khai; lọc theo storeId hoặc productId nếu muốn")
    @GetMapping("/public")
    public List<VoucherResponse> getPublicVouchers(@RequestParam(required = false) Long storeId,
                                                   @RequestParam(required = false) Long productId) {
        return manageVoucherUseCase.getPublicVouchers(storeId, productId).stream()
                .map(VoucherResponse::from)
                .toList();
    }

    @Operation(summary = "Khách hàng lưu voucher vào ví")
    @PostMapping("/{id}/claim")
    @ResponseStatus(HttpStatus.CREATED)
    public UserVoucherResponse claim(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return UserVoucherResponse.from(manageVoucherUseCase.claimVoucher(id, jwt.getSubject()));
    }

    @Operation(summary = "Xem ví voucher của tôi")
    @GetMapping("/my")
    public List<UserVoucherResponse> getMyWallet(@AuthenticationPrincipal Jwt jwt) {
        return manageVoucherUseCase.getMyWallet(jwt.getSubject()).stream()
                .map(UserVoucherResponse::from)
                .toList();
    }
}
