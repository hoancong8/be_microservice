package com.example.orderservice.infrastructure.config;

import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.application.usecase.CreateOrderUseCase;
import com.example.orderservice.application.usecase.GetMyOrdersUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public GetMyOrdersUseCase getMyOrdersUseCase(OrderRepositoryPort orderRepository) {
        return new GetMyOrdersUseCase(orderRepository);
    }

    @Bean
    public CreateOrderUseCase createOrderUseCase(OrderRepositoryPort orderRepository,
                                                 CatalogClientPort catalogClient) {
        return new CreateOrderUseCase(orderRepository, catalogClient);
    }
}
