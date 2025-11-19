# Copilot instructions — VehicleService / WarrantyClaimService

Mục tiêu nhanh: giúp AI agent hiểu cấu trúc project, cách khởi chạy service và cách kiểm thử API thực tế.

1) Big picture
- Đây là multi-module Spring Boot project với 2 service chính:
  - services/vehicle-service (package com.evwarranty.vehicle)
  - services/warranty-claim-service (package com.evwarranty.warrantyclaim)
- Docker Compose: VehicleService-WarrantyClaimService/docker-compose.yml — dùng để khởi dựng toàn bộ stack.
- Database migrations: mỗi service có thư mục src/main/resources/db/migration (Flyway-style).
- Config profiles: warranty-claim-service có application-dev.yml và application-prod.yml — profile `dev` dùng cho chạy cục bộ.

2) Build & run (developer/CI)
- Build toàn bộ module:
  - Với Maven: mvn -f VehicleService-WarrantyClaimService/pom.xml clean package
  - Dùng wrapper (Windows PowerShell): cd services/<service> && .\mvnw.cmd clean package
  - Unix/macOS: ./mvnw clean package
- Chạy nhanh bằng Spring Boot:
  - Windows: cd services\warranty-claim-service && .\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
  - Unix: ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
- Chạy bằng Docker Compose:
  - cd VehicleService-WarrantyClaimService
  - docker-compose -f docker-compose.yml up --build
  - (Thêm -d để chạy nền)

3) Tìm endpoint nhanh (không đoán rỗng):
- Liệt kê controllers / mappings để lấy đường dẫn chính xác:
  - PowerShell:
    - Get-ChildItem -Recurse VehicleService-WarrantyClaimService\services\* -Include *.java | Select-String -Pattern "@RestController","@RequestMapping","@GetMapping","@PostMapping"
  - Unix:
    - grep -R --line-number -E "@RestController|@RequestMapping|@GetMapping|@PostMapping" VehicleService-WarrantyClaimService/services
- Mở các file controller được liệt kê để biết route base và các method cụ thể.

4) Kiểm thử API (ví dụ chung)
- Sau khi service chạy, dùng curl / httpie / Postman:
  - GET (ví dụ): curl -v http://localhost:8080/<path-found-in-controller>
  - POST (JSON): curl -v -H "Content-Type: application/json" -d @payload.json http://localhost:8080/<path>
- Nếu cần profile dev: chắc chắn service chạy với profile = dev (tham số hoặc application-dev.yml được nạp).
- Nếu Docker Compose đang chạy, ports sẽ theo docker-compose.yml — kiểm tra file để biết port mapping.

5) Kiểm thử tự động
- Chạy unit & integration tests:
  - cd services\<service> && .\mvnw.cmd test  (Windows)
  - cd services/<service> && ./mvnw test (Unix)
- Chạy test cụ thể: mvn -Dtest=FullyQualifiedTestName test

6) Logs & troubleshooting
- warranty-claim-service có thư mục logs/ (runtime) — kiểm tra để xem lỗi khi chạy jar hoặc container.
- Nếu cần stacktrace, chạy jar trực tiếp: java -jar target\*.jar --spring.profiles.active=dev

7) File & chỗ cần xem ngay
- Docker Compose: VehicleService-WarrantyClaimService/docker-compose.yml
- Vehicle service: VehicleService-WarrantyClaimService/services/vehicle-service/src/main/java/com/evwarranty/vehicle (controllers/models)
- Warranty claim: VehicleService-WarrantyClaimService/services/warranty-claim-service/src/main/java/com/evwarranty/warrantyclaim
- Configs: VehicleService-WarrantyClaimService/services/warranty-claim-service/src/main/resources/application-dev.yml & application.yml
- DB migrations: services/*/src/main/resources/db/migration

8) Khi viết tests hoặc sửa API, làm theo pattern hiện có:
- Migrations được đưa theo resources/db/migration (Flyway naming V1__, V2__…)
- Đặt profile `dev` khi chạy local nếu muốn cấu hình tương tự phát triển

Nếu phần nào chưa rõ (ví dụ: route cụ thể hoặc cổng dịch vụ), cho biết bạn muốn test service nào (vehicle hoặc warranty-claim) — tôi sẽ liệt kê controllers và đưa ví dụ curl chính xác.
