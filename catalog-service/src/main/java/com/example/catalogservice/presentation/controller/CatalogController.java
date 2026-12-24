package com.example.catalogservice.presentation.controller;

import com.example.catalogservice.application.usecase.ManageCategoryUseCase;
import com.example.catalogservice.application.usecase.ManageProductUseCase;
import com.example.catalogservice.application.usecase.ManageStoreUseCase;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.common.storage.MinioStorageService;
import com.example.catalogservice.presentation.dto.request.CreateCategoryRequest;
import com.example.catalogservice.presentation.dto.request.CreateProductRequest;
import com.example.catalogservice.presentation.dto.request.CreateStoreRequest;
import com.example.catalogservice.presentation.dto.request.UpdateProductStatusRequest;
import com.example.catalogservice.presentation.dto.response.CategoryResponse;
import com.example.catalogservice.presentation.dto.response.MediaUploadResponse;
import com.example.catalogservice.presentation.dto.response.ProductResponse;
import com.example.catalogservice.presentation.dto.response.StoreResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
@Tag(name = "Catalog", description = "Quản lý cửa hàng, danh mục và sản phẩm")
public class CatalogController {

    private final ManageStoreUseCase manageStoreUseCase;
    private final ManageCategoryUseCase manageCategoryUseCase;
    private final ManageProductUseCase manageProductUseCase;
    private final MinioStorageService minioStorageService;

    @Operation(summary = "Xem danh sách cửa hàng", description = "Công khai, không cần đăng nhập")
    @GetMapping("/stores")
    public List<StoreResponse> getAllStores() {
        return manageStoreUseCase.getAll().stream()
                .map(StoreResponse::from)
                .toList();
    }

    @Operation(summary = "Xem thông tin cửa hàng theo ID", description = "Công khai, không cần đăng nhập")
    @GetMapping("/stores/{id}")
    public StoreResponse getStoreById(@PathVariable Long id) {
        return StoreResponse.from(manageStoreUseCase.getById(id));
    }

    @Operation(summary = "Xem thông tin cửa hàng của tôi", description = "Yêu cầu role MERCHANT")
    @GetMapping("/stores/me")
    @PreAuthorize("hasRole('MERCHANT')")
    public StoreResponse getMyStore(@AuthenticationPrincipal Jwt jwt) {
        return StoreResponse.from(manageStoreUseCase.getMyStore(jwt.getSubject()));
    }

    @Operation(summary = "Tạo cửa hàng mới", description = "Yêu cầu role MERCHANT; mỗi merchant chỉ tạo được 1 cửa hàng")
    @PostMapping("/stores")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MERCHANT')")
    public StoreResponse createStore(@Valid @RequestBody CreateStoreRequest request,
                                     @AuthenticationPrincipal Jwt jwt) {
        return StoreResponse.from(
                manageStoreUseCase.create(
                        jwt.getSubject(),
                        request.name(),
                        request.description(),
                        request.address(),
                        request.lat(),
                        request.lng()
                )
        );
    }

    @Operation(summary = "Cập nhật thông tin cửa hàng của tôi", description = "Yêu cầu role MERCHANT")
    @PutMapping("/stores/me")
    @PreAuthorize("hasRole('MERCHANT')")
    public StoreResponse updateMyStore(@Valid @RequestBody CreateStoreRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        return StoreResponse.from(
                manageStoreUseCase.updateMyStore(
                        jwt.getSubject(),
                        request.name(),
                        request.description(),
                        request.address(),
                        request.lat(),
                        request.lng(),
                        request.status()
                )
        );
    }

    @Operation(summary = "Xem danh sách danh mục", description = "Công khai, không cần đăng nhập")
    @GetMapping("/categories")
    public List<CategoryResponse> getAllCategories() {
        return manageCategoryUseCase.getAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Operation(summary = "Tạo danh mục mới", description = "Yêu cầu role MERCHANT hoặc ADMIN")
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public CategoryResponse createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return CategoryResponse.from(manageCategoryUseCase.create(request.name()));
    }

    @Operation(summary = "Xem danh sách sản phẩm", description = "Công khai, không cần đăng nhập")
    @GetMapping("/products")
    public List<ProductResponse> getAllProducts() {
        return manageProductUseCase.getAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Operation(summary = "Xem danh sách sản phẩm của cửa hàng tôi", description = "Yêu cầu role MERCHANT")
    @GetMapping("/products/me")
    @PreAuthorize("hasRole('MERCHANT')")
    public List<ProductResponse> getMyProducts(@AuthenticationPrincipal Jwt jwt) {
        return manageProductUseCase.getMyProducts(jwt.getSubject()).stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Operation(summary = "Upload ảnh sản phẩm/cửa hàng lên MinIO", description = "Yêu cầu role MERCHANT")
    @PostMapping(value = "/media/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('MERCHANT')")
    public MediaUploadResponse uploadMedia(@RequestParam("file") MultipartFile file) {
        try {
            MinioStorageService.StoredObject stored = minioStorageService.upload(
                    "products", file.getOriginalFilename(), file.getContentType(), file.getInputStream(), file.getSize()
            );
            return new MediaUploadResponse(stored.objectKey(), stored.url());
        } catch (IOException ex) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Không đọc được file tải lên");
        }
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
                        request.stock(),
                        request.imageUrl(),
                        request.isActive()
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
                        request.stock(),
                        request.imageUrl(),
                        request.isActive()
                )
        );
    }

    @Operation(summary = "Ẩn hoặc hiện sản phẩm", description = "Yêu cầu role MERCHANT và phải là chủ cửa hàng sở hữu sản phẩm")
    @PatchMapping("/products/{id}/status")
    @PreAuthorize("hasRole('MERCHANT')")
    public ProductResponse updateProductStatus(@PathVariable Long id,
                                               @Valid @RequestBody UpdateProductStatusRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        return ProductResponse.from(
                manageProductUseCase.updateStatus(jwt.getSubject(), id, request.isActive())
        );
    }
}
