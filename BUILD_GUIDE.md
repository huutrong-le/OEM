# 🏗️ HƯỚNG DẪN BUILD TẤT CẢ SERVICES

## 🎯 Có 3 cách để build tất cả services:

### **Phương pháp 1: Build song song (NHANH NHẤT - Khuyến nghị)**
```powershell
.\BUILD_ALL_PARALLEL.ps1
```
- ⚡ **Ưu điểm**: Build tất cả services đồng thời, tiết kiệm thời gian (~3-5 phút)
- 🔧 **Cách hoạt động**: Sử dụng PowerShell Jobs để chạy Maven build song song
- ✅ **Khi nào dùng**: Khi bạn cần build nhanh toàn bộ dự án

---

### **Phương pháp 2: Build tuần tự (CHI TIẾT HƠN)**
```powershell
.\BUILD_ALL_SERVICES.ps1
```
- 📋 **Ưu điểm**: Hiển thị output chi tiết từng service, dễ debug
- 🐢 **Nhược điểm**: Chậm hơn (~8-12 phút)
- ✅ **Khi nào dùng**: Khi cần xem log chi tiết hoặc debug lỗi build

---

### **Phương pháp 3: Maven thủ công (TỪ ROOT DIRECTORY)**

#### 3.1. Build tất cả với 1 lệnh (nếu có parent POM):
```powershell
mvn clean package -DskipTests
```

#### 3.2. Build từng service thủ công:
```powershell
# Discovery Server
cd discovery-server
.\mvnw.cmd clean package -DskipTests
cd ..

# API Gateway
cd api-gateway
.\mvnw.cmd clean package -DskipTests
cd ..

# User Role Service
cd User-Role-Service
.\mvnw.cmd clean package -DskipTests
cd ..

# Vehicle Service
cd vehicle-service
.\mvnw.cmd clean package -DskipTests
cd ..

# Warranty Claim Service
cd warranty-claim-service
.\mvnw.cmd clean package -DskipTests
cd ..

# Notification Service
cd notification-service
.\mvnw.cmd clean package -DskipTests
cd ..
```

---

## 📦 Kết quả build

Sau khi build thành công, các file JAR sẽ được tạo tại:

```
discovery-server/target/discovery-server-0.0.1-SNAPSHOT.jar
api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar
User-Role-Service/target/user-role-service-0.0.1-SNAPSHOT.jar
vehicle-service/target/vehicle-service-0.0.1-SNAPSHOT.jar
warranty-claim-service/target/warranty-claim-service-0.0.1-SNAPSHOT.jar
notification-service/target/notification-service-0.0.1-SNAPSHOT.jar
```

---

## 🚀 Sau khi build xong, làm gì tiếp theo?

### **Cách 1: Chạy với Docker Compose (Khuyến nghị)**
```powershell
docker compose up -d
```
- Docker sẽ tự động sử dụng các file JAR đã build
- Tất cả services + databases sẽ chạy trong containers

### **Cách 2: Chạy thủ công từng service**
```powershell
.\START_SERVICES.ps1
```
- Chạy từng service bằng Maven Wrapper
- Cần đảm bảo databases đã chạy trước

---

## ⚠️ Xử lý lỗi thường gặp

### **Lỗi 1: "mvnw.cmd không tìm thấy"**
**Nguyên nhân**: Đang ở sai thư mục  
**Giải pháp**:
```powershell
# Chuyển về thư mục root của project
cd C:\Project\PJ\XD-PhanMenHuongDoiTuong\OEM-ev
```

### **Lỗi 2: "Could not resolve dependencies"**
**Nguyên nhân**: Maven không tải được dependencies  
**Giải pháp**:
```powershell
# Clear Maven cache và build lại
rd -r "$env:USERPROFILE\.m2\repository" -Force
.\BUILD_ALL_PARALLEL.ps1
```

### **Lỗi 3: "Port already in use"**
**Nguyên nhân**: Service khác đang chạy trên cùng port  
**Giải pháp**:
```powershell
# Kiểm tra process đang dùng port
netstat -ano | findstr ":8080"
netstat -ano | findstr ":8761"

# Kill process theo PID
taskkill /F /PID [PID_NUMBER]
```

### **Lỗi 4: "Tests failed"**
**Giải pháp**: Bỏ qua tests khi build
```powershell
# Đã có sẵn flag -DskipTests trong scripts
# Nếu build thủ công, nhớ thêm:
.\mvnw.cmd clean package -DskipTests
```

### **Lỗi 5: Build thất bại do thiếu Java**
**Giải pháp**:
```powershell
# Kiểm tra Java version (cần Java 17)
java -version

# Nếu chưa có Java 17, download tại:
# https://adoptium.net/temurin/releases/?version=17
```

---

## 📊 So sánh các phương pháp

| Phương pháp | Thời gian | Chi tiết log | Dễ debug | Khuyến nghị |
|-------------|-----------|--------------|----------|-------------|
| BUILD_ALL_PARALLEL.ps1 | ⚡⚡⚡ 3-5 phút | ⭐⭐ Trung bình | ⭐⭐ Khó | ✅ Tốt nhất cho build nhanh |
| BUILD_ALL_SERVICES.ps1 | 🐢 8-12 phút | ⭐⭐⭐ Chi tiết | ⭐⭐⭐ Dễ | ✅ Tốt nhất cho debug |
| Maven thủ công | 🐌 10-15 phút | ⭐⭐⭐ Rất chi tiết | ⭐⭐⭐ Rất dễ | 🔧 Cho advanced users |
| Docker Compose | ⏰ 20-40 phút | ⭐ Ít | ⭐ Rất khó | 🐳 Build + Run cùng lúc |

---

## 💡 Tips & Tricks

### **Tip 1: Build chỉ những service thay đổi**
```powershell
# Chỉ build 1 service
cd vehicle-service
.\mvnw.cmd clean package -DskipTests
```

### **Tip 2: Build với tests (để kiểm tra code quality)**
```powershell
# Bỏ flag -DskipTests
.\mvnw.cmd clean package
```

### **Tip 3: Build offline (nếu đã có dependencies)**
```powershell
.\mvnw.cmd clean package -DskipTests -o
```

### **Tip 4: Build với multiple threads (nhanh hơn)**
```powershell
.\mvnw.cmd clean package -DskipTests -T 1C
# -T 1C = 1 thread per CPU core
```

### **Tip 5: Xem kích thước file JAR**
```powershell
Get-ChildItem -Path *\target\*.jar -Recurse | Select-Object FullName, @{Name="Size(MB)";Expression={[math]::Round($_.Length/1MB, 2)}}
```

---

## 🎓 Workflow khuyến nghị

### **Cho Developer (phát triển hàng ngày)**
```powershell
# 1. Build service đang làm việc
cd vehicle-service
.\mvnw.cmd clean package -DskipTests

# 2. Chạy service đó
.\mvnw.cmd spring-boot:run
```

### **Cho Testing (kiểm tra toàn bộ hệ thống)**
```powershell
# 1. Build tất cả
.\BUILD_ALL_PARALLEL.ps1

# 2. Chạy với Docker
docker compose up -d

# 3. Test
.\demo-api-test.ps1
```

### **Cho Production Deployment**
```powershell
# 1. Build với tests
.\mvnw.cmd clean package

# 2. Tạo Docker images
docker compose build

# 3. Deploy
docker compose up -d
```

---

## 📞 Cần giúp đỡ?

- 📖 Xem hướng dẫn chi tiết: `MANUAL_STARTUP_GUIDE.md`
- 🚀 Quick start: `QUICK_START.md`
- 🔐 Hướng dẫn login: `HUONG_DAN_DANG_NHAP_FRONTEND.md`
- 🐳 Docker guide: `HUONG_DAN_CHAY_DU_AN.md`

---

**Tóm lại**: Dùng `.\BUILD_ALL_PARALLEL.ps1` để build nhanh nhất! 🚀
