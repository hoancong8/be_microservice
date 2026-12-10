package com.example.catalogservice.application.usecase;

import com.example.catalogservice.application.port.output.CategoryRepositoryPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.catalogservice.domain.model.Category;

import java.util.List;

public class ManageCategoryUseCase {

    private final CategoryRepositoryPort categoryRepository;

    public ManageCategoryUseCase(CategoryRepositoryPort categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category create(String name) {
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DomainException(DomainErrorType.CONFLICT, "Danh mục đã tồn tại");
        }
        return categoryRepository.save(new Category(null, name));
    }
}
