package com.example.catalogservice.application.port.output;

import com.example.catalogservice.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
    List<Product> findAll();
    List<Product> findByStoreId(Long storeId);
    Optional<Product> findById(Long id);
    Product save(Product product);
}
