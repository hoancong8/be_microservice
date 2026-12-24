package com.example.deliveryservice.infrastructure.config;

import com.example.deliveryservice.application.port.output.CatalogClientPort;
import com.example.deliveryservice.application.port.output.DeliveryRepositoryPort;
import com.example.deliveryservice.application.port.output.NotificationRepositoryPort;
import com.example.deliveryservice.application.port.output.OrderClientPort;
import com.example.deliveryservice.application.usecase.GetMyNotificationsUseCase;
import com.example.deliveryservice.application.usecase.ManageDeliveryUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public ManageDeliveryUseCase manageDeliveryUseCase(DeliveryRepositoryPort deliveryRepository,
                                                       NotificationRepositoryPort notificationRepository,
                                                       OrderClientPort orderClient,
                                                       CatalogClientPort catalogClient) {
        return new ManageDeliveryUseCase(deliveryRepository, notificationRepository, orderClient, catalogClient);
    }

    @Bean
    public GetMyNotificationsUseCase getMyNotificationsUseCase(NotificationRepositoryPort notificationRepository) {
        return new GetMyNotificationsUseCase(notificationRepository);
    }
}
