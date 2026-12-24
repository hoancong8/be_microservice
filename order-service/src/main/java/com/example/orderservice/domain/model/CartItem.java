package com.example.orderservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Long id;
    private String keycloakId;
    private Long storeId;
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private String imageUrl;
    private Integer quantity;
    private Instant updatedAt;

    public BigDecimal lineSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
