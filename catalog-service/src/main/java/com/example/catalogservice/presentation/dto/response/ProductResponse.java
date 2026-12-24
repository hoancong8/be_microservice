package com.example.catalogservice.presentation.dto.response;

import com.example.catalogservice.domain.model.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        Long storeId,
        String storeName,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String imageUrl,
        Boolean isActive
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getStoreId(),
                product.getStoreName(),
                product.getCategoryId(),
                product.getCategoryName(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getImageUrl(),
                product.getIsActive()
        );
    }
}
