# Giai đoạn 1: Dùng JDK 17 để build ra file .jar chạy được (bootJar)
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app
ARG SERVICE_NAME

COPY . .
# Cấp quyền thực thi cho gradlew (quan trọng khi build từ Windows) và chỉ build bootJar
RUN chmod +x gradlew && ./gradlew :${SERVICE_NAME}:bootJar --no-daemon

# Giai đoạn 2: Chỉ lấy JRE 17 + file .jar vừa build cho image nhẹ
FROM eclipse-temurin:17-jre
WORKDIR /app
ARG SERVICE_NAME
COPY --from=builder /app/${SERVICE_NAME}/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]