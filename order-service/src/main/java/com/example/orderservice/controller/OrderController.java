package com.example.orderservice.controller;

import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final RestClient userServiceClient;

    public OrderController(OrderRepository orderRepository,
                           @Value("${services.user.url}") String userServiceUrl) {
        this.orderRepository = orderRepository;
        this.userServiceClient = RestClient.builder().baseUrl(userServiceUrl).build();
    }

    /** Lấy danh sách tất cả đơn hàng. */
    @GetMapping
    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    /** Tạo đơn hàng mới sau khi gọi sang user-service xác minh userId tồn tại. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody Order order) {
        verifyUserExists(order.getUserId());
        return orderRepository.save(order);
    }

    private void verifyUserExists(Long userId) {
        try {
            userServiceClient.get()
                    .uri("/api/users/{id}", userId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User không tồn tại: " + userId);
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Không kết nối được tới user-service");
        }
    }
}
