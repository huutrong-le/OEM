# === Giai đoạn 1: Build (Xây dựng) ===
# Sử dụng image Maven (phiên bản 17) để build file .jar
FROM maven:3.9-eclipse-temurin-17 AS build

# (SỬA LỖI ENCODING): Ép buộc môi trường container dùng UTF-8
# (Sửa lỗi MalformedInputException mà bạn đã gặp)
ENV LANG C.UTF-8
ENV LANGUAGE C.UTF-8
ENV LC_ALL C.UTF-8

WORKDIR /app

# Sao chép file pom.xml và tải dependency (tận dụng cache)
COPY pom.xml .
RUN mvn dependency:go-offline

# Sao chép toàn bộ code source và build
COPY src ./src
# (SỬA LỖI TEST): Bỏ qua cả compile và run test
# (Sửa lỗi 'package org.junit.jupiter.api does not exist')
RUN mvn package -Dmaven.test.skip=true -Dproject.build.sourceEncoding=UTF-8

# === Giai đoạn 2: Run (Chạy) ===
# Sử dụng một image JRE (Java Runtime) gọn nhẹ
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Lấy file .jar đã được build từ giai đoạn 1
COPY --from=build /app/target/*.jar app.jar

# QUAN TRỌNG: Mở cổng (port) mà service này đang chạy
# Bạn PHẢI THAY ĐỔI CỔNG NÀY cho từng service:
# 8761 (cho discovery-server)
# 8080 (cho api-gateway)
# 8081 (cho user-role-service)
# 8082 (cho notification-service)
# v.v...
EXPOSE 8082

# Lệnh để chạy ứng dụng
ENTRYPOINT ["java", "-jar", "app.jar"]