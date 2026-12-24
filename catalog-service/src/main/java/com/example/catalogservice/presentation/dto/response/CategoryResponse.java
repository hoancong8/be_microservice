package com.example.catalogservice.presentation.dto.response;

import com.example.catalogservice.domain.model.Category;

public record CategoryResponse(
        Long id,
        String name
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
