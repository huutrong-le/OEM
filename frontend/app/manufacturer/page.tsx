"use client";

import { useAuth } from "../context/AuthContext";

export default function ManufacturerPage() {
  const { user, logout } = useAuth();

  return (
    <div style={{ padding: '20px' }}>
      <h1>Chào mừng đến Trang Nhà sản xuất (Manufacturer)</h1>
      <p>
        Bạn đã đăng nhập với tư cách: {user?.sub}
      </p>
      <p>
        Vai trò của bạn: {user?.roles.join(', ')}
      </p>
      <button 
        onClick={logout} 
        style={{ marginTop: '20px', color: 'red' }}
      >
        Đăng xuất
      </button>
    </div>
  );
}
