package com.example.userservice.presentation.controller;

import com.example.userservice.application.usecase.ManageMerchantApplicationUseCase;
import com.example.userservice.application.usecase.ManageShipperApplicationUseCase;
import com.example.userservice.presentation.dto.request.ApplyMerchantRequest;
import com.example.userservice.presentation.dto.request.ApplyShipperRequest;
import com.example.userservice.presentation.dto.response.MerchantProfileResponse;
import com.example.userservice.presentation.dto.response.ShipperProfileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Partners", description = "Đăng ký & Admin duyệt người bán (Merchant) và Shipper (gắn role Keycloak)")
public class PartnerController {

    private final ManageMerchantApplicationUseCase merchantApplicationUseCase;
    private final ManageShipperApplicationUseCase shipperApplicationUseCase;

    @Operation(summary = "Đăng ký trở thành người bán hàng (Merchant)")
    @PostMapping("/merchants/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantProfileResponse applyMerchant(@Valid @RequestBody ApplyMerchantRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        return MerchantProfileResponse.from(merchantApplicationUseCase.apply(
                jwt.getSubject(),
                request.taxCode(),
                request.bankName(),
                request.bankAccountNumber(),
                request.bankAccountHolder()
        ));
    }

    @Operation(summary = "Xem hồ sơ đăng ký người bán của tôi")
    @GetMapping("/merchants/me")
    public MerchantProfileResponse getMyMerchantProfile(@AuthenticationPrincipal Jwt jwt) {
        return MerchantProfileResponse.from(merchantApplicationUseCase.getMyProfile(jwt.getSubject()));
    }

    @Operation(summary = "Admin xem danh sách hồ sơ người bán theo trạng thái", description = "Yêu cầu role ADMIN")
    @GetMapping("/admin/merchants")
    @PreAuthorize("hasRole('ADMIN')")
    public List<MerchantProfileResponse> getMerchantsByStatus(@RequestParam(defaultValue = "PENDING") String status) {
        return merchantApplicationUseCase.getByStatus(status).stream()
                .map(MerchantProfileResponse::from)
                .toList();
    }

    @Operation(summary = "Admin duyệt hồ sơ người bán & cấp role MERCHANT trên Keycloak", description = "Yêu cầu role ADMIN")
    @PostMapping("/admin/merchants/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public MerchantProfileResponse approveMerchant(@PathVariable Long id) {
        return MerchantProfileResponse.from(merchantApplicationUseCase.approve(id));
    }

    @Operation(summary = "Admin từ chối hồ sơ người bán", description = "Yêu cầu role ADMIN")
    @PostMapping("/admin/merchants/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public MerchantProfileResponse rejectMerchant(@PathVariable Long id) {
        return MerchantProfileResponse.from(merchantApplicationUseCase.reject(id));
    }

    @Operation(summary = "Đăng ký trở thành Shipper")
    @PostMapping("/shippers/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public ShipperProfileResponse applyShipper(@Valid @RequestBody ApplyShipperRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        return ShipperProfileResponse.from(shipperApplicationUseCase.apply(
                jwt.getSubject(),
                request.vehicleType(),
                request.licensePlate()
        ));
    }

    @Operation(summary = "Xem hồ sơ đăng ký Shipper của tôi")
    @GetMapping("/shippers/me")
    public ShipperProfileResponse getMyShipperProfile(@AuthenticationPrincipal Jwt jwt) {
        return ShipperProfileResponse.from(shipperApplicationUseCase.getMyProfile(jwt.getSubject()));
    }

    @Operation(summary = "Admin xem danh sách hồ sơ Shipper theo trạng thái", description = "Yêu cầu role ADMIN")
    @GetMapping("/admin/shippers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ShipperProfileResponse> getShippersByStatus(@RequestParam(defaultValue = "PENDING") String status) {
        return shipperApplicationUseCase.getByStatus(status).stream()
                .map(ShipperProfileResponse::from)
                .toList();
    }

    @Operation(summary = "Admin duyệt hồ sơ Shipper & cấp role SHIPPER trên Keycloak", description = "Yêu cầu role ADMIN")
    @PostMapping("/admin/shippers/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ShipperProfileResponse approveShipper(@PathVariable Long id) {
        return ShipperProfileResponse.from(shipperApplicationUseCase.approve(id));
    }

    @Operation(summary = "Admin từ chối hồ sơ Shipper", description = "Yêu cầu role ADMIN")
    @PostMapping("/admin/shippers/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ShipperProfileResponse rejectShipper(@PathVariable Long id) {
        return ShipperProfileResponse.from(shipperApplicationUseCase.reject(id));
    }
}
