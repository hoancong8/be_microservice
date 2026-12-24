package com.example.deliveryservice.infrastructure.client;

import com.example.common.exception.DomainErrorType;
import com.example.common.exception.DomainException;
import com.example.deliveryservice.application.port.output.OrderClientPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class OrderClientAdapter implements OrderClientPort {

    private final RestClient orderClient;
    private final String internalSecret;

    public OrderClientAdapter(@Value("${services.order.url}") String orderServiceUrl,
                              @Value("${internal.service-secret}") String internalSecret) {
        this.orderClient = RestClient.builder().baseUrl(orderServiceUrl).build();
        this.internalSecret = internalSecret;
    }

    @Override
    public OrderInfo fetchOrder(Long orderId, String authorizationHeader) {
        try {
            OrderInfo order = orderClient.get()
                    .uri("/api/orders/{id}", orderId)
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(OrderInfo.class);
            if (order == null) {
                throw new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy đơn hàng: " + orderId);
            }
            return order;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DomainException(DomainErrorType.NOT_FOUND, "Không tìm thấy đơn hàng: " + orderId);
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized ex) {
            throw new DomainException(DomainErrorType.FORBIDDEN, "Bạn không có quyền truy cập đơn hàng này");
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới order-service");
        }
    }

    @Override
    public void syncOrderStatus(Long orderId, String status) {
        try {
            orderClient.post()
                    .uri("/internal/orders/{id}/status", orderId)
                    .header("X-Internal-Secret", internalSecret)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("status", status))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException ex) {
            throw new DomainException(DomainErrorType.BAD_REQUEST,
                    "Không thể đồng bộ trạng thái đơn hàng #" + orderId + ": " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new DomainException(DomainErrorType.SERVICE_UNAVAILABLE, "Không kết nối được tới order-service");
        }
    }
}
