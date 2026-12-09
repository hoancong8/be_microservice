# Microservices Rules (Easy Future Split)

Dự án này là hệ thống Microservices (`api-gateway`, `user-service`, `order-service`). Mọi code mới phải tuân thủ các quy tắc dưới đây để có thể tách riêng database hoặc tách hẳn service bất cứ lúc nào mà **không phải sửa code Java**:

## 1. Cô lập dữ liệu theo Service (Database-per-Service)
- Mỗi service chỉ được quyền đọc/ghi các bảng do chính service đó quản lý (`user-service` -> `users`, `order-service` -> `orders`).
- Kể cả khi đang tạm dùng chung 1 database PostgreSQL (`demo`), **TUYỆT ĐỐI KHÔNG**:
  - Dùng `@ManyToOne`, `@OneToMany`, `@ManyToMany` hoặc `FOREIGN KEY` trỏ sang bảng của service khác.
  - Viết câu SQL `JOIN` hoặc gọi `Repository` trực tiếp vào bảng của service khác.
  - Dùng `@Transactional` với kỳ vọng rollback xuyên suốt 2 service khác nhau.

## 2. Tham chiếu & Quan hệ giữa 2 Service khác nhau
- Chỉ lưu **ID tham chiếu** dưới dạng trường dữ liệu thông thường (ví dụ `private Long userId;`, `private Long productId;`).
- Với quan hệ **N-N** giữa 2 service (ví dụ `Order` — `Product`), đặt bảng trung gian (ví dụ `order_items`) ở phía service giữ nghiệp vụ chính và chỉ lưu ID của service kia (kèm snapshot tên/giá tại thời điểm giao dịch nếu cần lưu lịch sử).
- Nếu 2 bảng luôn phải query chéo và sửa đồng thời với nhau, hãy giữ chúng trong **cùng 1 service** thay vì tách đôi.

## 3. Giao tiếp giữa các Service & Cấu hình môi trường
- Khi cần kiểm tra hoặc lấy dữ liệu từ service khác, phải gọi qua **API** (`RestClient`) hoặc **Event** (Kafka/RabbitMQ), không đọc chéo DB.
- Mọi địa chỉ DB và URL gọi service trong `application.properties` phải viết theo mẫu `${ENV_VAR:default_localhost}` để chạy được cả trên máy local lẫn trong Docker.
- Đặt tên bảng PostgreSQL ở dạng số nhiều (`users`, `orders`...) để tránh trùng từ khóa hệ thống (`user`, `order`).
