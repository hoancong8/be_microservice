package com.example.orderservice.application.port.output;

import java.math.BigDecimal;
import java.util.List;

public interface CatalogClientPort {

    ProductInfo fetchProduct(Long productId);

    StoreInfo fetchStoreById(Long storeId);

    StoreInfo fetchMyStore(String authorizationHeader);

    List<ProductInfo> fetchMyProducts(String authorizationHeader);

    record ProductInfo(Long id, Long storeId, String name, BigDecimal price, Integer stock,
                       String imageUrl, Boolean isActive) {
    }

    record StoreInfo(Long id, String ownerKeycloakId, String name, String address, Double lat, Double lng) {
    }
}
