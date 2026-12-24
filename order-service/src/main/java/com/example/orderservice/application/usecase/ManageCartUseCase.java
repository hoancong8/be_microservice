package com.example.orderservice.application.usecase;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.application.port.output.CartRepositoryPort;
import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.domain.model.CartItem;

import java.util.List;

public class ManageCartUseCase {

    private final CartRepositoryPort cartRepository;
    private final CatalogClientPort catalogClient;

    public ManageCartUseCase(CartRepositoryPort cartRepository, CatalogClientPort catalogClient) {
        this.cartRepository = cartRepository;
        this.catalogClient = catalogClient;
    }

    public List<CartItem> getMyCart(String keycloakId) {
        return cartRepository.findByKeycloakId(keycloakId);
    }

    public CartItem addItem(String keycloakId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Số lượng phải >= 1");
        }
        CatalogClientPort.ProductInfo product = fetchValidPurchasableProduct(keycloakId, productId);

        CartItem existing = cartRepository.findByKeycloakIdAndProductId(keycloakId, productId).orElse(null);
        int newQty = (existing != null ? existing.getQuantity() : 0) + quantity;
        if (product.stock() < newQty) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Sản phẩm không đủ tồn kho");
        }

        CartItem toSave = existing != null
                ? new CartItem(existing.getId(), keycloakId, product.storeId(), product.id(),
                product.name(), product.price(), product.imageUrl(), newQty, null)
                : new CartItem(null, keycloakId, product.storeId(), product.id(),
                product.name(), product.price(), product.imageUrl(), newQty, null);
        return cartRepository.save(toSave);
    }

    public void updateItemQuantity(String keycloakId, Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            cartRepository.deleteByKeycloakIdAndProductId(keycloakId, productId);
            return;
        }
        CartItem existing = cartRepository.findByKeycloakIdAndProductId(keycloakId, productId)
                .orElseThrow(() -> new DomainException(DomainErrorType.NOT_FOUND, "Sản phẩm không có trong giỏ hàng"));
        CatalogClientPort.ProductInfo product = fetchValidPurchasableProduct(keycloakId, productId);
        if (product.stock() < quantity) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Sản phẩm không đủ tồn kho");
        }
        existing.setProductName(product.name());
        existing.setUnitPrice(product.price());
        existing.setImageUrl(product.imageUrl());
        existing.setQuantity(quantity);
        cartRepository.save(existing);
    }

    public void removeItem(String keycloakId, Long productId) {
        cartRepository.deleteByKeycloakIdAndProductId(keycloakId, productId);
    }

    public void clearCart(String keycloakId) {
        cartRepository.deleteByKeycloakId(keycloakId);
    }

    private CatalogClientPort.ProductInfo fetchValidPurchasableProduct(String keycloakId, Long productId) {
        CatalogClientPort.ProductInfo product = catalogClient.fetchProduct(productId);
        if (Boolean.FALSE.equals(product.isActive())) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Sản phẩm hiện đã ngừng bán");
        }
        CatalogClientPort.StoreInfo store = catalogClient.fetchStoreById(product.storeId());
        if (keycloakId.equals(store.ownerKeycloakId())) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Chủ cửa hàng không thể thêm sản phẩm của chính mình vào giỏ");
        }
        return product;
    }
}
