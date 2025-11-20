# === Giai đoạn 1: Build (Xây dựng) ===
# Sử dụng image Maven (phiên bản 17-eclipse-temurin) để build file .jar
FROM maven:3.9.5-eclipse-temurin-17 AS build

ENV LANG C.UTF-8
ENV LANGUAGE C.UTF-8
ENV LC_ALL C.UTF-8

# Đặt thư mục làm việc bên trong container
WORKDIR /app

# Sao chép file pom.xml và tải dependency (tận dụng cache)
COPY pom.xml .
RUN mvn dependency:go-offline

# Sao chép toàn bộ code source và build
COPY src ./src
RUN mvn package -Dmaven.test.skip=true -Dproject.build.sourceEncoding=UTF-8

# === Giai đoạn 2: Run (Chạy) ===
# Sử dụng một image JRE (Java Runtime) gọn nhẹ
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Lấy file .jar đã được build từ giai đoạn 1
# (Hãy thay 'User-Role-Service' bằng tên artifactId trong file pom.xml của bạn)
# VÍ DỤ: 'user-role-service-0.0.1-SNAPSHOT.jar'
COPY --from=build /app/target/*.jar app.jar

# (QUAN TRỌNG) Mở cổng (port) mà service này đang chạy
# 8761 cho discovery-server
# 8080 cho api-gateway
# 8081 cho user-role-service
# BẠN CẦN THAY ĐỔI CỔNG NÀY CHO TỪNG SERVICE
EXPOSE 8081

# Lệnh để chạy ứng dụng
ENTRYPOINT ["java", "-jar", "app.jar"]