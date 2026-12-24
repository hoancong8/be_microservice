package com.example.catalogservice.application.usecase;

import com.example.catalogservice.application.port.output.CategoryRepositoryPort;
import com.example.catalogservice.application.port.output.ProductRepositoryPort;
import com.example.catalogservice.application.port.output.StoreRepositoryPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.catalogservice.domain.model.Category;
import com.example.catalogservice.domain.model.Product;
import com.example.catalogservice.domain.model.Store;

import java.math.BigDecimal;
import java.util.List;

public class ManageProductUseCase {

    private final StoreRepositoryPort storeRepository;
    private final CategoryRepositoryPort categoryRepository;
    private final ProductRepositoryPort productRepository;

    public ManageProductUseCase(StoreRepositoryPort storeRepository,
                                CategoryRepositoryPort categoryRepository,
                                ProductRepositoryPort productRepository) {
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public List<Product> getMyProducts(String ownerKeycloakId) {
        Store store = storeRepository.findByOwnerKeycloakId(ownerKeycloakId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Bạn chưa tạo cửa hàng"));
        return productRepository.findByStoreId(store.getId());
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy sản phẩm: " + id));
    }

    public Product create(String ownerKeycloakId, Long categoryId,
                          String name, String description, BigDecimal price, Integer stock,
                          String imageUrl, Boolean isActive) {
        Store store = storeRepository.findByOwnerKeycloakId(ownerKeycloakId)
                .orElseThrow(() -> new DomainException(DomainErrorType.BAD_REQUEST, "Bạn chưa tạo cửa hàng"));
        Category category = findCategory(categoryId);

        Product product = new Product(
                null, store.getId(), store.getName(),
                category.getId(), category.getName(),
                name, description, price, stock,
                imageUrl, isActive != null ? isActive : true, null
        );
        return productRepository.save(product);
    }

    public Product update(String ownerKeycloakId, Long productId, Long categoryId,
                          String name, String description, BigDecimal price, Integer stock,
                          String imageUrl, Boolean isActive) {
        Product product = findOwnedProduct(ownerKeycloakId, productId);
        Category category = findCategory(categoryId);
        product.setCategoryId(category.getId());
        product.setCategoryName(category.getName());
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setImageUrl(imageUrl);
        if (isActive != null) {
            product.setIsActive(isActive);
        }
        return productRepository.save(product);
    }

    public Product updateStatus(String ownerKeycloakId, Long productId, boolean isActive) {
        Product product = findOwnedProduct(ownerKeycloakId, productId);
        product.setIsActive(isActive);
        return productRepository.save(product);
    }

    private Product findOwnedProduct(String ownerKeycloakId, Long productId) {
        Product product = getById(productId);
        Store store = storeRepository.findById(product.getStoreId())
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy cửa hàng"));
        product.ensureOwnedBy(ownerKeycloakId, store.getOwnerKeycloakId());
        return product;
    }

    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy danh mục"));
    }
}
