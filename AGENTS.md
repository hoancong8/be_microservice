# Microservices Rules (Easy Future Split)

Dự án này là hệ thống Microservices (`api-gateway`, `user-service`, `catalog-service`, `order-service`, `payment-service`, `delivery-service`, cùng thư viện dùng chung `common`). Mọi code mới phải tuân thủ các quy tắc dưới đây để có thể tách riêng database hoặc tách hẳn service bất cứ lúc nào mà **không phải sửa code Java**:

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

## 4. Bảo mật Cấu hình & Không Hardcode (No Hardcoded Config / Secrets)
- **TUYỆT ĐỐI KHÔNG** viết cứng (hardcode) mật khẩu, secret key, API key, token, tài khoản quản trị, URL dịch vụ, tên realm/client hoặc các thông số thay đổi theo môi trường vào trong code Java.
- Toàn bộ thông số cấu hình phải khai báo trong `application.properties` theo mẫu `${ENV_VAR:default}` và đọc vào Java thông qua `@ConfigurationProperties` (hoặc `@Value`).
- Các thông tin nhạy cảm thật (mật khẩu DB, mật khẩu admin Keycloak, secret thanh toán, key bên thứ 3...) chỉ lưu trong file `.env` (đã chặn bởi `.gitignore` và `.dockerignore`) và ghi tên biến mẫu vào `.env.example`.

## 5. Module dùng chung (`common`)
- Các thành phần thuần kỹ thuật dùng lặp ở nhiều service (Exception chuẩn `DomainException`/`DomainErrorType`, `GlobalExceptionHandler`, `KeycloakJwtConverter`, `OpenApiConfig`, Event DTO của RabbitMQ/Kafka, tiện ích chung) **phải gom vào module thư viện `common`** thay vì copy-paste sang từng service.
- **TUYỆT ĐỐI KHÔNG** đặt `@Entity`, `JpaRepository`, cấu hình `datasource`, hay logic nghiệp vụ riêng của bất kỳ service nào vào trong `common`.
- `common` chỉ build ra `.jar` thư viện (`bootJar` tắt), không chạy thành server/container Docker riêng; các Spring Bean/Advice dùng chung trong `common` phải khai báo qua `AutoConfiguration.imports`.
- **Phụ thuộc một chiều (`service` ➔ `common`)**: `common` **TUYỆT ĐỐI KHÔNG** phụ thuộc ngược vào bất kỳ service nào, sẵn sàng bật `maven-publish` để tách repo hoặc phát hành thành thư viện độc lập bất cứ lúc nào.
- **Kiểm soát dependency (`api` vs `implementation`)**: Không khai báo `api(...)` trong `common/build.gradle.kts` cho thư viện nặng hoặc đặc thù (Kafka/RabbitMQ client, DB driver...) nếu không phải service nào cũng dùng, tránh ép các service khác (như `api-gateway`) gánh dependency thừa.

## 6. Cấu trúc Clean Architecture bên trong từng Microservice
Mỗi microservice nghiệp vụ (`user-service`, `catalog-service`, `order-service`, `payment-service`, `delivery-service`) bắt buộc tổ chức theo 4 tầng với mũi tên phụ thuộc hướng vào trong (`presentation` & `infrastructure` ➔ `application` ➔ `domain`); riêng `api-gateway` giữ gọn phần định tuyến & `SecurityConfig`:
- **`domain/`** (`model/`, `service/` khi cần): Java thuần 100%, **TUYỆT ĐỐI KHÔNG** import `org.springframework.*` hay `jakarta.persistence.*`. Chứa quy tắc nghiệp vụ cốt lõi và ném `DomainException` từ `common`.
- **`application/`** (`usecase/`, `port/output/`): Java thuần, điều phối Use Case thông qua Output Port (`interface` như `*RepositoryPort`, `*ClientPort`); **KHÔNG** gắn `@Service`/`@Repository` trong tầng này.
- **`infrastructure/`** (`persistence/entity|repository|adapter`, `client/`, `security/`, `config/`, `messaging/`):
  - Chứa `*JpaEntity` (`@Entity`), `SpringData*Repository`, và `*RepositoryAdapter` (`implements *RepositoryPort`, chuyển đổi `JpaEntity <-> Domain Model`).
  - Đăng ký Spring Bean cho các Use Case tại `UseCaseConfig`.
  - `SecurityConfig` dùng `KeycloakJwtConverter` từ `common`, bật `@EnableMethodSecurity` và luôn mở `.permitAll()` cho `/v3/api-docs/**` và `/error`.
- **`presentation/`** (`controller/`, `dto/request/`, `dto/response/`):
  - Validate đầu vào bằng `@Valid`, gắn mô tả Swagger (`@Tag`, `@Operation`), lấy `keycloakId` từ `@AuthenticationPrincipal Jwt jwt` (`jwt.getSubject()`).
  - **KHÔNG** gọi thẳng `Repository` hay trả thẳng `*JpaEntity` ra HTTP response.

## 7. Phân quyền API & Kiểm tra sở hữu dữ liệu (RBAC + Ownership)
- **Phân quyền theo Role (`@PreAuthorize`)**: Mọi endpoint dành riêng cho `ADMIN`, `MERCHANT`, `SHIPPER` (hoặc `CUSTOMER` khi giới hạn riêng) phải gắn `@PreAuthorize` rõ ràng trong Controller.
- **Thứ tự rule trong `SecurityConfig`**: Khi đặt endpoint riêng tư (ví dụ `/api/catalog/stores/me`, `/api/catalog/products/me`) dưới prefix có `.permitAll()` (như `GET /api/catalog/**`), bắt buộc khai báo `.authenticated()` cho endpoint riêng tư **trước** dòng `.permitAll()` ở cả `api-gateway` lẫn microservice.
- **Kiểm tra quyền sở hữu (Ownership)**: Ngoài `@PreAuthorize` theo role, mọi thao tác xem/sửa/xóa tài nguyên riêng (`Store`, `Product`, `Order`, `Delivery`, `Voucher`, `Payment`) bắt buộc đối chiếu `jwt.getSubject()` hoặc `storeId` thực tế của chủ sở hữu (không tin `storeId`/`userId` do client gửi lên).
- **Ẩn dữ liệu nhạy cảm theo vai trò**: Không trả thông tin mật của vai trò khác ra response (ví dụ `otpCode` nhận hàng chỉ trả cho chính khách đặt đơn, ẩn với `MERCHANT` và `SHIPPER`).
- **Endpoint nội bộ liên service (`/internal/**`)**: Không mở route qua `api-gateway` và bắt buộc xác thực bằng header `X-Internal-Secret` đối chiếu với biến môi trường `${INTERNAL_SERVICE_SECRET}` (so sánh constant-time bằng `MessageDigest.isEqual`).

## 8. Checklist trước khi code
- Trước khi viết code mới, luôn đối chiếu lại Mục 1–7 để đảm bảo không vi phạm tách DB, không hardcode cấu hình, tái sử dụng `common`, giữ đúng 4 tầng Clean Architecture và gắn đủ phân quyền + ownership cho mọi API mới.
