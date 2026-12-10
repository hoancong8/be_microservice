package com.example.catalogservice.infrastructure.persistence.adapter;

import com.example.catalogservice.application.port.output.CategoryRepositoryPort;
import com.example.catalogservice.domain.model.Category;
import com.example.catalogservice.infrastructure.persistence.entity.CategoryJpaEntity;
import com.example.catalogservice.infrastructure.persistence.repository.SpringDataCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepositoryPort {

    private final SpringDataCategoryRepository springDataRepository;

    @Override
    public List<Category> findAll() {
        return springDataRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Category> findById(Long id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return springDataRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public Category save(Category category) {
        CategoryJpaEntity entity = new CategoryJpaEntity();
        entity.setId(category.getId());
        entity.setName(category.getName());
        return toDomain(springDataRepository.save(entity));
    }

    private Category toDomain(CategoryJpaEntity entity) {
        return new Category(entity.getId(), entity.getName());
    }
}
