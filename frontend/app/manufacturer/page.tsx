"use client";
import { useAuth } from "../context/AuthContext"; // (1) Import AuthContext

export default function ManufacturerPage() { // (2) Đảm bảo có 'export default'
  const { user, logout } = useAuth();

  return (
    <div style={{ padding: "20px" }}>
      <h1>Chào mừng đến Trang Hãng Sản Xuất Xe (EVM Staff)</h1>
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