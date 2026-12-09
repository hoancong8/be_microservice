package com.example.orderservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
// Tránh dùng "order" vì là từ khóa SQL (ORDER BY)
@Table(name = "orders")
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Trong Microservices, order-service chỉ lưu userId (không tạo khóa ngoại trực tiếp sang bảng users)
    @NotNull(message = "userId không được để trống")
    @Column(nullable = false)
    private Long userId;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Column(nullable = false)
    private String productName;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải >= 1")
    @Column(nullable = false)
    private Integer quantity;
}
