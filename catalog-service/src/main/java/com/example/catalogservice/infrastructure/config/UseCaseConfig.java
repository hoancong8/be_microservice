package com.example.catalogservice.infrastructure.config;

import com.example.catalogservice.application.port.output.CategoryRepositoryPort;
import com.example.catalogservice.application.port.output.ProductRepositoryPort;
import com.example.catalogservice.application.port.output.StoreRepositoryPort;
import com.example.catalogservice.application.usecase.ManageCategoryUseCase;
import com.example.catalogservice.application.usecase.ManageProductUseCase;
import com.example.catalogservice.application.usecase.ManageStoreUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public ManageStoreUseCase manageStoreUseCase(StoreRepositoryPort storeRepository) {
        return new ManageStoreUseCase(storeRepository);
    }

    @Bean
    public ManageCategoryUseCase manageCategoryUseCase(CategoryRepositoryPort categoryRepository) {
        return new ManageCategoryUseCase(categoryRepository);
    }

    @Bean
    public ManageProductUseCase manageProductUseCase(StoreRepositoryPort storeRepository,
                                                     CategoryRepositoryPort categoryRepository,
                                                     ProductRepositoryPort productRepository) {
        return new ManageProductUseCase(storeRepository, categoryRepository, productRepository);
    }
}
