package com.example.catalogservice.infrastructure.persistence.repository;

import com.example.catalogservice.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataProductRepository extends JpaRepository<ProductJpaEntity, Long> {

    @EntityGraph(attributePaths = {"store", "category"})
    List<ProductJpaEntity> findAll();

    @EntityGraph(attributePaths = {"store", "category"})
    List<ProductJpaEntity> findByStoreId(Long storeId);

    @EntityGraph(attributePaths = {"store", "category"})
    Optional<ProductJpaEntity> findById(Long id);
}
