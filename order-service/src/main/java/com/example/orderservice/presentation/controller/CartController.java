package com.example.orderservice.presentation.controller;

import com.example.orderservice.application.usecase.ManageCartUseCase;
import com.example.orderservice.presentation.dto.request.CartItemRequest;
import com.example.orderservice.presentation.dto.request.UpdateCartItemRequest;
import com.example.orderservice.presentation.dto.response.CartItemResponse;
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
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Quản lý giỏ hàng của người mua")
public class CartController {

    private final ManageCartUseCase manageCartUseCase;

    @Operation(summary = "Xem giỏ hàng của tôi")
    @GetMapping
    public List<CartItemResponse> getMyCart(@AuthenticationPrincipal Jwt jwt) {
        return manageCartUseCase.getMyCart(jwt.getSubject()).stream()
                .map(CartItemResponse::from)
                .toList();
    }

    @Operation(summary = "Thêm sản phẩm vào giỏ hàng")
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartItemResponse addItem(@Valid @RequestBody CartItemRequest request,
                                    @AuthenticationPrincipal Jwt jwt) {
        return CartItemResponse.from(
                manageCartUseCase.addItem(jwt.getSubject(), request.productId(), request.quantity())
        );
    }

    @Operation(summary = "Cập nhật số lượng sản phẩm trong giỏ (<= 0 sẽ xóa khỏi giỏ)")
    @PatchMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateQuantity(@PathVariable Long productId,
                               @Valid @RequestBody UpdateCartItemRequest request,
                               @AuthenticationPrincipal Jwt jwt) {
        manageCartUseCase.updateItemQuantity(jwt.getSubject(), productId, request.quantity());
    }

    @Operation(summary = "Xóa 1 sản phẩm khỏi giỏ hàng")
    @DeleteMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@PathVariable Long productId, @AuthenticationPrincipal Jwt jwt) {
        manageCartUseCase.removeItem(jwt.getSubject(), productId);
    }

    @Operation(summary = "Xóa toàn bộ giỏ hàng")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(@AuthenticationPrincipal Jwt jwt) {
        manageCartUseCase.clearCart(jwt.getSubject());
    }
}
