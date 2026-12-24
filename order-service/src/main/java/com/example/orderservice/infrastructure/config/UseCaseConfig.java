package com.example.orderservice.infrastructure.config;

import com.example.orderservice.application.port.output.CartRepositoryPort;
import com.example.orderservice.application.port.output.CatalogClientPort;
import com.example.orderservice.application.port.output.OrderEventPublisherPort;
import com.example.orderservice.application.port.output.OrderRepositoryPort;
import com.example.orderservice.application.port.output.VoucherRepositoryPort;
import com.example.orderservice.application.usecase.*;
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
                                                 CatalogClientPort catalogClient,
                                                 VoucherRepositoryPort voucherRepository,
                                                 CartRepositoryPort cartRepository,
                                                 OrderEventPublisherPort orderEventPublisher) {
        return new CreateOrderUseCase(orderRepository, catalogClient, voucherRepository, cartRepository, orderEventPublisher);
    }

    @Bean
    public ManageMerchantOrderUseCase manageMerchantOrderUseCase(OrderRepositoryPort orderRepository,
                                                                 CatalogClientPort catalogClient,
                                                                 VoucherRepositoryPort voucherRepository,
                                                                 OrderEventPublisherPort orderEventPublisher) {
        return new ManageMerchantOrderUseCase(orderRepository, catalogClient, voucherRepository, orderEventPublisher);
    }

    @Bean
    public ManageVoucherUseCase manageVoucherUseCase(VoucherRepositoryPort voucherRepository,
                                                     CatalogClientPort catalogClient) {
        return new ManageVoucherUseCase(voucherRepository, catalogClient);
    }

    @Bean
    public ManageCartUseCase manageCartUseCase(CartRepositoryPort cartRepository,
                                               CatalogClientPort catalogClient) {
        return new ManageCartUseCase(cartRepository, catalogClient);
    }
}
