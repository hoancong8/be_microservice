package com.example.deliveryservice.presentation.controller;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.common.storage.MinioStorageService;
import com.example.deliveryservice.application.usecase.GetMyNotificationsUseCase;
import com.example.deliveryservice.application.usecase.ManageDeliveryUseCase;
import com.example.deliveryservice.presentation.dto.request.CompleteDeliveryRequest;
import com.example.deliveryservice.presentation.dto.request.CreateDeliveryRequest;
import com.example.deliveryservice.presentation.dto.request.UpdatePackingProofRequest;
import com.example.deliveryservice.presentation.dto.response.DeliveryResponse;
import com.example.deliveryservice.presentation.dto.response.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
@Tag(name = "Deliveries", description = "Quản lý vận đơn, bằng chứng đóng gói, nhận/lấy/giao hàng và thông báo")
public class DeliveryController {

    private final ManageDeliveryUseCase manageDeliveryUseCase;
    private final GetMyNotificationsUseCase getMyNotificationsUseCase;
    private final MinioStorageService minioStorageService;

    @Operation(summary = "Tạo vận đơn mới", description = "Yêu cầu role MERCHANT; tự lấy thông tin đơn & địa chỉ shop, hỗ trợ shippingType (INSTANT/STANDARD)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public DeliveryResponse create(@Valid @RequestBody CreateDeliveryRequest request,
                                   @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return DeliveryResponse.from(manageDeliveryUseCase.create(
                request.orderId(),
                authorizationHeader,
                request.shippingType(),
                request.packingProofUrl(),
                request.pickupAddress(),
                request.pickupLat(),
                request.pickupLng(),
                request.dropoffAddress(),
                request.dropoffLat(),
                request.dropoffLng()
        ), false);
    }

    @Operation(summary = "Xem danh sách vận đơn của cửa hàng tôi", description = "Yêu cầu role MERCHANT")
    @GetMapping("/merchant")
    @PreAuthorize("hasRole('MERCHANT')")
    public List<DeliveryResponse> getMyStoreDeliveries(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return manageDeliveryUseCase.getMyStoreDeliveries(authorizationHeader).stream()
                .map(d -> DeliveryResponse.from(d, false))
                .toList();
    }

    @Operation(summary = "Xem danh sách vận đơn theo ID cửa hàng", description = "Yêu cầu role MERCHANT và phải là chủ cửa hàng đó")
    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasRole('MERCHANT')")
    public List<DeliveryResponse> getStoreDeliveries(@PathVariable Long storeId,
                                                     @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return manageDeliveryUseCase.getStoreDeliveries(storeId, authorizationHeader).stream()
                .map(d -> DeliveryResponse.from(d, false))
                .toList();
    }

    @Operation(summary = "Upload video/ảnh bằng chứng đóng gói lên MinIO", description = "Yêu cầu role MERCHANT và phải là chủ shop của vận đơn")
    @PostMapping(value = "/{id}/packing-proof", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MERCHANT')")
    public DeliveryResponse uploadPackingProof(@PathVariable Long id,
                                               @RequestParam("file") MultipartFile file,
                                               @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        manageDeliveryUseCase.ensureMerchantOwnsDelivery(id, authorizationHeader);
        try {
            MinioStorageService.StoredObject stored = minioStorageService.upload(
                    "deliveries/" + id, file.getOriginalFilename(), file.getContentType(), file.getInputStream(), file.getSize()
            );
            return DeliveryResponse.from(
                    manageDeliveryUseCase.attachPackingProof(id, authorizationHeader, stored.url()),
                    false
            );
        } catch (IOException ex) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Không đọc được file tải lên");
        }
    }

    @Operation(summary = "Gắn link video/ảnh bằng chứng đóng gói cho vận đơn", description = "Yêu cầu role MERCHANT")
    @PatchMapping("/{id}/packing-proof")
    @PreAuthorize("hasRole('MERCHANT')")
    public DeliveryResponse attachPackingProofUrl(@PathVariable Long id,
                                                  @Valid @RequestBody UpdatePackingProofRequest request,
                                                  @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return DeliveryResponse.from(
                manageDeliveryUseCase.attachPackingProof(id, authorizationHeader, request.packingProofUrl()),
                false
        );
    }

    @Operation(summary = "Xem danh sách vận đơn đang chờ shipper nhận", description = "Yêu cầu role SHIPPER")
    @GetMapping("/waiting")
    @PreAuthorize("hasRole('SHIPPER')")
    public List<DeliveryResponse> getWaiting() {
        return manageDeliveryUseCase.getWaiting().stream()
                .map(d -> DeliveryResponse.from(d, false))
                .toList();
    }

    @Operation(summary = "Xem vận đơn của tôi (Khách hàng hoặc Shipper)", description = "Chỉ khách đặt hàng mới nhìn thấy mã OTP")
    @GetMapping("/my")
    public List<DeliveryResponse> getMyDeliveries(@AuthenticationPrincipal Jwt jwt) {
        String subject = jwt.getSubject();
        return manageDeliveryUseCase.getMyDeliveries(subject).stream()
                .map(d -> DeliveryResponse.from(d, subject.equals(d.getCustomerKeycloakId())))
                .toList();
    }

    @Operation(summary = "Shipper nhận đơn giao hàng", description = "Yêu cầu role SHIPPER")
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('SHIPPER')")
    public DeliveryResponse accept(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return DeliveryResponse.from(manageDeliveryUseCase.accept(id, jwt.getSubject()), false);
    }

    @Operation(summary = "Shipper xác nhận đã lấy hàng từ shop", description = "Yêu cầu role SHIPPER")
    @PostMapping("/{id}/pickup")
    @PreAuthorize("hasRole('SHIPPER')")
    public DeliveryResponse pickup(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return DeliveryResponse.from(manageDeliveryUseCase.pickup(id, jwt.getSubject()), false);
    }

    @Operation(summary = "Shipper xác nhận giao xong bằng mã OTP", description = "Yêu cầu role SHIPPER và nhập đúng mã OTP của khách")
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('SHIPPER')")
    public DeliveryResponse complete(@PathVariable Long id,
                                     @Valid @RequestBody CompleteDeliveryRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return DeliveryResponse.from(manageDeliveryUseCase.complete(id, jwt.getSubject(), request.otpCode()), false);
    }

    @Operation(summary = "Xem thông báo giao hàng của tôi")
    @GetMapping("/notifications")
    public List<NotificationResponse> getMyNotifications(@AuthenticationPrincipal Jwt jwt) {
        return getMyNotificationsUseCase.execute(jwt.getSubject()).stream()
                .map(NotificationResponse::from)
                .toList();
    }
}
