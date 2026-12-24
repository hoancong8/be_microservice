package com.example.userservice.presentation.controller;

import com.example.userservice.application.usecase.ForgotPasswordUseCase;
import com.example.userservice.application.usecase.LoginUseCase;
import com.example.userservice.application.usecase.LogoutUseCase;
import com.example.userservice.application.usecase.RefreshTokenUseCase;
import com.example.userservice.application.usecase.RegisterUserUseCase;
import com.example.userservice.presentation.dto.request.ForgotPasswordRequest;
import com.example.userservice.presentation.dto.request.LoginRequest;
import com.example.userservice.presentation.dto.request.LogoutRequest;
import com.example.userservice.presentation.dto.request.RegisterRequest;
import com.example.userservice.presentation.dto.response.AuthTokenResponse;
import com.example.userservice.presentation.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Đăng ký, đăng nhập và quên mật khẩu (giao tiếp qua Keycloak)")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final ForgotPasswordUseCase forgotPasswordUseCase;

    @Operation(summary = "Đăng ký tài khoản mới", description = "Tạo tài khoản trên Keycloak (role CUSTOMER) và khởi tạo hồ sơ trong user_db")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return UserResponse.from(
                registerUserUseCase.execute(
                        request.username(),
                        request.email(),
                        request.password(),
                        request.fullName()
                )
        );
    }

    @Operation(summary = "Đăng nhập", description = "Xác thực qua Keycloak và trả về JWT accessToken / refreshToken")
    @PostMapping("/login")
    public AuthTokenResponse login(@Valid @RequestBody LoginRequest request) {
        return AuthTokenResponse.from(
                loginUseCase.execute(request.username(), request.password())
        );
    }

    @Operation(summary = "Làm mới token", description = "Dùng refreshToken để lấy accessToken mới (cập nhật role sau khi được duyệt)")
    @PostMapping("/refresh")
    public AuthTokenResponse refresh(@Valid @RequestBody LogoutRequest request) {
        return AuthTokenResponse.from(
                refreshTokenUseCase.execute(request.refreshToken())
        );
    }

    @Operation(summary = "Đăng xuất", description = "Thu hồi refreshToken và đóng phiên đăng nhập trên Keycloak")
    @PostMapping("/logout")
    public Map<String, String> logout(@Valid @RequestBody LogoutRequest request) {
        logoutUseCase.execute(request.refreshToken());
        return Map.of("message", "Đăng xuất thành công");
    }

    @Operation(summary = "Quên mật khẩu", description = "Yêu cầu Keycloak gửi email chứa link đặt lại mật khẩu (cần cấu hình SMTP trên Keycloak)")
    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        forgotPasswordUseCase.execute(request.email());
        return Map.of("message", "Nếu email tồn tại, hệ thống đã gửi hướng dẫn đặt lại mật khẩu");
    }
}
