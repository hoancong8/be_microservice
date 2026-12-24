package com.example.catalogservice.infrastructure.persistence.adapter;

import com.example.catalogservice.application.port.output.ProductRepositoryPort;
import com.example.catalogservice.domain.model.Product;
import com.example.catalogservice.infrastructure.persistence.entity.CategoryJpaEntity;
import com.example.catalogservice.infrastructure.persistence.entity.ProductJpaEntity;
import com.example.catalogservice.infrastructure.persistence.entity.StoreJpaEntity;
import com.example.catalogservice.infrastructure.persistence.repository.SpringDataCategoryRepository;
import com.example.catalogservice.infrastructure.persistence.repository.SpringDataProductRepository;
import com.example.catalogservice.infrastructure.persistence.repository.SpringDataStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    private final SpringDataProductRepository productRepository;
    private final SpringDataStoreRepository storeRepository;
    private final SpringDataCategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByStoreId(Long storeId) {
        return productRepository.findByStoreId(storeId).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional
    public Product save(Product domain) {
        StoreJpaEntity storeRef = storeRepository.getReferenceById(domain.getStoreId());
        CategoryJpaEntity categoryRef = categoryRepository.getReferenceById(domain.getCategoryId());

        ProductJpaEntity entity = domain.getId() != null
                ? productRepository.findById(domain.getId()).orElseGet(ProductJpaEntity::new)
                : new ProductJpaEntity();

        entity.setStore(storeRef);
        entity.setCategory(categoryRef);
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setPrice(domain.getPrice());
        entity.setStock(domain.getStock());
        entity.setImageUrl(domain.getImageUrl());
        entity.setIsActive(domain.getIsActive() != null ? domain.getIsActive() : true);

        ProductJpaEntity saved = productRepository.save(entity);
        return new Product(
                saved.getId(),
                storeRef.getId(),
                storeRef.getName(),
                categoryRef.getId(),
                categoryRef.getName(),
                saved.getName(),
                saved.getDescription(),
                saved.getPrice(),
                saved.getStock(),
                saved.getImageUrl(),
                saved.getIsActive(),
                saved.getVersion()
        );
    }

    private Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getStore().getId(),
                entity.getStore().getName(),
                entity.getCategory().getId(),
                entity.getCategory().getName(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getStock(),
                entity.getImageUrl(),
                entity.getIsActive(),
                entity.getVersion()
        );
    }
}
