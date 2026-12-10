package com.example.userservice.presentation.controller;

import com.example.userservice.application.usecase.GetOrCreateProfileUseCase;
import com.example.userservice.application.usecase.UpdateProfileUseCase;
import com.example.userservice.presentation.dto.request.UpdateProfileRequest;
import com.example.userservice.presentation.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Quản lý hồ sơ nghiệp vụ người dùng (gắn với Keycloak)")
public class UserController {

    private final GetOrCreateProfileUseCase getOrCreateProfileUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;

    @Operation(summary = "Lấy hồ sơ cá nhân", description = "Tự động tạo hồ sơ mặc định nếu người dùng đăng nhập lần đầu (Lazy Sync)")
    @GetMapping("/me")
    public UserResponse getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        return UserResponse.from(
                getOrCreateProfileUseCase.execute(jwt.getSubject(), resolveFallbackName(jwt))
        );
    }

    @Operation(summary = "Cập nhật hồ sơ cá nhân", description = "Cập nhật họ tên, số điện thoại và địa chỉ giao hàng mặc định")
    @PutMapping("/me")
    public UserResponse updateMyProfile(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody UpdateProfileRequest request) {
        return UserResponse.from(
                updateProfileUseCase.execute(
                        jwt.getSubject(),
                        resolveFallbackName(jwt),
                        request.fullName(),
                        request.phone(),
                        request.defaultAddress()
                )
        );
    }

    private String resolveFallbackName(Jwt jwt) {
        String name = jwt.getClaimAsString("name");
        return name != null ? name : jwt.getClaimAsString("preferred_username");
    }
}
