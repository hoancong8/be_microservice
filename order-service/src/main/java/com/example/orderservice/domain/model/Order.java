package com.example.orderservice.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private String keycloakId;
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private String status;

    public static Order createPending(String keycloakId, Long productId,
                                      String productName, BigDecimal unitPrice, Integer quantity) {
        return new Order(null, keycloakId, productId, productName, unitPrice, quantity, "PENDING");
    }
}
