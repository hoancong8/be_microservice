package com.example.orderservice.application.port.output;

import java.math.BigDecimal;

public interface CatalogClientPort {

    ProductInfo fetchProduct(Long productId);

    record ProductInfo(Long id, String name, BigDecimal price, Integer stock) {
    }
}
