package com.example.userservice.presentation.controller;

import com.example.userservice.application.usecase.LoginUseCase;
import com.example.userservice.application.usecase.RegisterUserUseCase;
import com.example.userservice.presentation.dto.request.LoginRequest;
import com.example.userservice.presentation.dto.request.RegisterRequest;
import com.example.userservice.presentation.dto.response.AuthTokenResponse;
import com.example.userservice.presentation.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Đăng ký & đăng nhập (giao tiếp qua Keycloak)")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;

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
}
