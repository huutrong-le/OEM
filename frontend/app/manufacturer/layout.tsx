"use client";
import { useAuth } from "../context/AuthContext";
import { useRouter } from "next/navigation";
import { ReactNode, useEffect } from "react";

export default function ManufacturerLayout({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const router = useRouter();

  // (1) KIỂM TRA QUYỀN EVM STAFF
  const isEvmStaff = user?.roles.some(role => role === 'ROLE_EVM_STAFF' || role === 'ROLE_ADMIN');

  useEffect(() => {
    if (!loading && !user) {
      router.push('/'); // Không đăng nhập -> về trang chủ
    } else if (!loading && user && !isEvmStaff) { // (2) KHÔNG PHẢI EVM STAFF -> về trang chủ
      router.push('/');
    }
  }, [user, loading, isEvmStaff, router]);

  if (loading || !user || !isEvmStaff) { // (3) HIỂN THỊ LOADING
    return (
      <div className="flex min-h-screen w-full items-center justify-center">
        Đang tải (Hãng sản xuất) hoặc bạn không có quyền truy cập...
      </div>
    );
  }

  // (4) NẾU ĐÚNG, HIỂN THỊ NỘI DUNG
  // (Bạn có thể thêm Sidebar/Layout riêng cho Hãng ở đây)
  return (
    <div>
      {children}
    </div>
  );
}