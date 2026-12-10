package com.example.catalogservice.presentation.controller;

import com.example.catalogservice.application.usecase.ManageCategoryUseCase;
import com.example.catalogservice.application.usecase.ManageProductUseCase;
import com.example.catalogservice.application.usecase.ManageStoreUseCase;
import com.example.catalogservice.domain.model.Category;
import com.example.catalogservice.domain.model.Store;
import com.example.catalogservice.presentation.dto.request.CreateCategoryRequest;
import com.example.catalogservice.presentation.dto.request.CreateProductRequest;
import com.example.catalogservice.presentation.dto.request.CreateStoreRequest;
import com.example.catalogservice.presentation.dto.response.ProductResponse;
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
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Quản lý cửa hàng, danh mục và sản phẩm")
public class CatalogController {

    private final ManageStoreUseCase manageStoreUseCase;
    private final ManageCategoryUseCase manageCategoryUseCase;
    private final ManageProductUseCase manageProductUseCase;

    @Operation(summary = "Xem danh sách cửa hàng", description = "Công khai, không cần đăng nhập")
    @GetMapping("/stores")
    public List<Store> getAllStores() {
        return manageStoreUseCase.getAll();
    }

    @Operation(summary = "Tạo cửa hàng mới", description = "Yêu cầu role MERCHANT; mỗi merchant chỉ tạo được 1 cửa hàng")
    @PostMapping("/stores")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MERCHANT')")
    public Store createStore(@Valid @RequestBody CreateStoreRequest request,
                             @AuthenticationPrincipal Jwt jwt) {
        return manageStoreUseCase.create(jwt.getSubject(), request.name(), request.description());
    }

    @Operation(summary = "Xem danh sách danh mục", description = "Công khai, không cần đăng nhập")
    @GetMapping("/categories")
    public List<Category> getAllCategories() {
        return manageCategoryUseCase.getAll();
    }

    @Operation(summary = "Tạo danh mục mới", description = "Yêu cầu role MERCHANT hoặc ADMIN")
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Category createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return manageCategoryUseCase.create(request.name());
    }

    @Operation(summary = "Xem danh sách sản phẩm", description = "Công khai, không cần đăng nhập")
    @GetMapping("/products")
    public List<ProductResponse> getAllProducts() {
        return manageProductUseCase.getAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Operation(summary = "Xem chi tiết sản phẩm theo ID", description = "Công khai, không cần đăng nhập")
    @GetMapping("/products/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return ProductResponse.from(manageProductUseCase.getById(id));
    }

    @Operation(summary = "Đăng bán sản phẩm mới", description = "Yêu cầu role MERCHANT và đã tạo cửa hàng")
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MERCHANT')")
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return ProductResponse.from(
                manageProductUseCase.create(
                        jwt.getSubject(),
                        request.categoryId(),
                        request.name(),
                        request.description(),
                        request.price(),
                        request.stock()
                )
        );
    }

    @Operation(summary = "Cập nhật sản phẩm", description = "Yêu cầu role MERCHANT và phải là chủ cửa hàng sở hữu sản phẩm")
    @PutMapping("/products/{id}")
    @PreAuthorize("hasRole('MERCHANT')")
    public ProductResponse updateProduct(@PathVariable Long id,
                                         @Valid @RequestBody CreateProductRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return ProductResponse.from(
                manageProductUseCase.update(
                        jwt.getSubject(),
                        id,
                        request.categoryId(),
                        request.name(),
                        request.description(),
                        request.price(),
                        request.stock()
                )
        );
    }
}
