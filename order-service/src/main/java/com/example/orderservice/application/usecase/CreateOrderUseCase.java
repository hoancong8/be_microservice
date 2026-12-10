package com.example.orderservice.application.usecase;

import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.orderservice.domain.model.Order;

public class CreateOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final CatalogClientPort catalogClient;

    public CreateOrderUseCase(OrderRepositoryPort orderRepository, CatalogClientPort catalogClient) {
        this.orderRepository = orderRepository;
        this.catalogClient = catalogClient;
    }

    public Order execute(String keycloakId, Long productId, Integer quantity) {
        CatalogClientPort.ProductInfo product = catalogClient.fetchProduct(productId);
        if (product.stock() < quantity) {
            throw new DomainException(DomainErrorType.BAD_REQUEST, "Sản phẩm không đủ tồn kho");
        }
        Order order = Order.createPending(keycloakId, product.id(), product.name(), product.price(), quantity);
        return orderRepository.save(order);
    }
}
