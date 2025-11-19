// app/admin/layout.tsx
"use client"; // Cần cho "Log Out" và kiểm tra auth

import { useAuth } from "../context/AuthContext";
import { useRouter } from "next/navigation";
import { ReactNode, useEffect } from "react";

// (Đây là code HTML <aside>...</aside> từ file của bạn)
function Sidebar() {
  const { user, logout } = useAuth(); // Lấy user và hàm logout

  // Lấy tên user hoặc email để hiển thị
  const displayName = user?.sub || "Admin"; // 'sub' là username
  const displayEmail = user?.email || "admin@evwarranty.com"; // (Bạn cần thêm email vào token nếu muốn)

  return (
    <aside className="flex flex-col w-64 bg-white dark:bg-gray-900/50 border-r border-gray-200 dark:border-gray-800 p-4 sticky top-0 h-screen">
      <div className="flex items-center gap-3 mb-8">
        <div className="bg-primary rounded-lg p-2 text-white">
          <span className="material-symbols-outlined" style={{ fontSize: "28px" }}>electric_car</span>
        </div>
        <h1 className="text-xl font-bold text-gray-900 dark:text-white">EV Warranty</h1>
      </div>
      <div className="flex flex-col gap-4 mb-auto">
        <div className="flex flex-col gap-2">
          {/* (Các link khác, bạn có thể dùng component <Link> của Next.js) */}
          <a className="flex items-center gap-3 px-3 py-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800" href="#">
            <span className="material-symbols-outlined text-gray-600 dark:text-gray-400">dashboard</span>
            <p className="text-sm font-medium text-gray-700 dark:text-gray-300">Dashboard</p>
          </a>
          <a className="flex items-center gap-3 px-3 py-2 rounded-lg bg-primary/10 dark:bg-primary/20 text-primary" href="/admin">
            <span className="material-symbols-outlined !font-bold">group</span>
            <p className="text-sm font-medium">User Management</p>
          </a>
          {/* ... các link khác ... */}
        </div>
      </div>
      <div className="flex flex-col gap-1 border-t border-gray-200 dark:border-gray-800 pt-4">
        <div className="flex gap-3 items-center">
          <div className="bg-center bg-no-repeat aspect-square bg-cover rounded-full size-10" style={{ backgroundImage: 'url("https://avatar.vercel.sh/admin")' }}></div>
          <div className="flex flex-col">
            <h1 className="text-sm font-medium text-gray-900 dark:text-white">{displayName}</h1>
            <p className="text-xs text-secondary-text dark:text-gray-400">{displayEmail}</p>
          </div>
        </div>
        <button 
          onClick={logout} // (Kết nối hàm logout)
          className="flex items-center gap-3 px-3 py-2 mt-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 text-left"
        >
          <span className="material-symbols-outlined text-gray-600 dark:text-gray-400">logout</span>
          <p className="text-sm font-medium text-gray-700 dark:text-gray-300">Log Out</p>
        </button>
      </div>
    </aside>
  );
}


// (Đây là Layout chính, đã bao gồm Security Guard)
export default function AdminLayout({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth();
  const router = useRouter();

  const isAdmin = user?.roles.some(role => role === 'ROLE_ADMIN');

  useEffect(() => {
    if (!loading && !user) {
      // Nếu load xong và không có user, đá về trang chủ
      router.push('/'); 
    } else if (!loading && user && !isAdmin) {
      // Nếu load xong, có user, nhưng không phải admin, đá về trang chủ
      router.push('/');
    }
  }, [user, loading, isAdmin, router]);

  // (Hiển thị màn hình loading trong khi chờ check auth)
  if (loading || !user || !isAdmin) {
    return (
      <div className="flex min-h-screen w-full items-center justify-center">
        Đang tải hoặc bạn không có quyền truy cập...
      </div>
    );
  }

  // (Nếu là Admin, hiển thị layout và nội dung trang)
  return (
    <div className="relative flex min-h-screen w-full font-display bg-background-light dark:bg-background-dark text-gray-900 dark:text-gray-100">
      <Sidebar />
      <main className="flex-1 p-8 overflow-y-auto">
        <div className="max-w-7xl mx-auto">
          {children}
        </div>
      </main>
    </div>
  );
}