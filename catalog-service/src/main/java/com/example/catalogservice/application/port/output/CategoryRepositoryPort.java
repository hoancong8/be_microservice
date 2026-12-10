package com.example.catalogservice.application.port.output;

import com.example.catalogservice.domain.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepositoryPort {
    List<Category> findAll();
    Optional<Category> findById(Long id);
    boolean existsByNameIgnoreCase(String name);
    Category save(Category category);
}
