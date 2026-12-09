// Khai báo package chứa Entity của user-service
package com.example.userservice.entity;

// Import các annotation chuẩn JPA (Jakarta Persistence) dùng để ánh xạ class Java với bảng trong DB
import jakarta.persistence.*;
// Import annotation kiểm tra dữ liệu đầu vào (validation)
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
// Import annotation @Getter / @Setter của Lombok để tự sinh các hàm get/set
import lombok.Getter;
import lombok.Setter;

// Đánh dấu class này là một Entity (đại diện cho 1 bảng trong database; mỗi object User tương ứng 1 dòng dữ liệu)
@Entity
// Chỉ định tên bảng trong PostgreSQL là "users" (tránh dùng "user" vì đây là từ khóa hệ thống của PostgreSQL)
@Table(name = "users")
// Lombok tự động tạo getId(), getUsername(), getEmail() khi biên dịch
@Getter
// Lombok tự động tạo setId(...), setUsername(...), setEmail(...) khi biên dịch
@Setter
public class User {

    // Đánh dấu thuộc tính "id" là khóa chính (Primary Key) của bảng
    @Id
    // Giá trị id do database tự động tăng khi thêm dòng mới
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Cột "id" kiểu số nguyên lớn (Long -> BIGINT trong PostgreSQL)
    private Long id;

    // Không cho phép chuỗi rỗng hoặc toàn dấu cách khi gửi lên API
    @NotBlank(message = "Username không được để trống")
    // Cấu hình cột "username": không được null (NOT NULL) và giá trị không được trùng nhau (UNIQUE)
    @Column(nullable = false, unique = true)
    private String username;

    // Không cho phép rỗng và phải đúng định dạng email
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    // Cấu hình cột "email": bắt buộc có giá trị (NOT NULL) và không được trùng lặp giữa các user (UNIQUE)
    @Column(nullable = false, unique = true)
    private String email;
}
