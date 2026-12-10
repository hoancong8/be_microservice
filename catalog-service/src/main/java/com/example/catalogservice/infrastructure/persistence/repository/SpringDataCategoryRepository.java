package com.example.catalogservice.infrastructure.persistence.repository;

import com.example.catalogservice.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCategoryRepository extends JpaRepository<CategoryJpaEntity, Long> {
    boolean existsByNameIgnoreCase(String name);
}
