package com.example.catalogservice.presentation.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotNull(message = "categoryId không được để trống") Long categoryId,
        @NotBlank(message = "Tên sản phẩm không được để trống") String name,
        String description,
        @NotNull(message = "Giá bán không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá bán phải > 0") BigDecimal price,
        @NotNull(message = "Tồn kho không được để trống")
        @Min(value = 0, message = "Tồn kho phải >= 0") Integer stock,
        String imageUrl,
        Boolean isActive
) {
}
