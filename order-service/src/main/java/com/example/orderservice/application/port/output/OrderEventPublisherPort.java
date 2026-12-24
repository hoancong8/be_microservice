package com.example.orderservice.application.port.output;

import com.example.orderservice.domain.model.Order;

public interface OrderEventPublisherPort {

    void publishOrderCreated(Order order);

    void publishOrderUpdated(Order order);
}
