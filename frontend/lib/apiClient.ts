import axios from 'axios';
import { useAuth } from '@/app/context/AuthContext'; // Import AuthContext

// (1) Tạo một "instance" của axios
const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_BASE_URL, // Đọc URL từ .env.local
  headers: {
    'Content-Type': 'application/json',
  },
});

// (2) Thiết lập "Interceptor" (Bộ đánh chặn) cho Request
// Đoạn code này sẽ chạy TRƯỚC KHI bất kỳ request nào được gửi đi
apiClient.interceptors.request.use(
  (config) => {
    // Chúng ta không thể dùng hook 'useAuth' ở đây (vì đây là file JS/TS thường)
    // Thay vào đó, chúng ta đọc trực tiếp từ localStorage.
    const token = localStorage.getItem('accessToken'); 
    
    if (token) {
      // Nếu có token, đính kèm nó vào header Authorization
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    // Xử lý lỗi request (hiếm khi xảy ra ở đây)
    return Promise.reject(error);
  }
);

// (3) (Tùy chọn nâng cao) Thiết lập Interceptor cho Response
// Đoạn code này sẽ chạy SAU KHI nhận được phản hồi từ server
apiClient.interceptors.response.use(
  (response) => {
    // Nếu response OK (status 2xx), chỉ cần trả về data
    return response;
  },
  (error) => {
    // Xử lý các lỗi chung
    if (error.response && error.response.status === 401) {
      // LỖI 401 (Unauthorized)
      // Nghĩa là token đã hết hạn hoặc không hợp lệ
      console.error("Token hết hạn hoặc không hợp lệ, đang đăng xuất...");
      
      // Xóa token cũ
      localStorage.removeItem('accessToken');
      
      // Tải lại trang để đưa người dùng về trang đăng nhập
      // AuthContext sẽ tự động phát hiện token không còn
      window.location.href = '/'; // Chuyển về trang chủ (nơi có form login)
    }
    
    // Trả về lỗi để component có thể xử lý (ví dụ: hiển thị thông báo)
    return Promise.reject(error);
  }
);

export default apiClient;