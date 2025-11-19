"use client";

import { 
  createContext, 
  useContext, 
  useState, 
  useEffect, 
  ReactNode 
} from "react";
import { jwtDecode } from "jwt-decode"; 

// (1) SỬA LỖI 1: EXPORT interface này để file (auth)/page.tsx có thể dùng
export interface UserPayload {
  sub: string; // Username
  roles: string[];
  email: string;
}

interface AuthContextType {
  user: UserPayload | null;
  token: string | null;
  // (2) SỬA LỖI 2: Hàm login giờ sẽ trả về UserPayload (hoặc null nếu lỗi)
  login: (token: string) => UserPayload | null; 
  logout: () => void;
  loading: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(null);
  const [user, setUser] = useState<UserPayload | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    try {
      const storedToken = localStorage.getItem("accessToken");
      if (storedToken) {
        const decodedUser = jwtDecode<UserPayload>(storedToken);
        setUser(decodedUser);
        setToken(storedToken);
      }
    } catch (error) {
      localStorage.removeItem("accessToken");
    } finally {
      setLoading(false); 
    }
  }, []); 

  // (7) Hàm đăng nhập ĐÃ NÂNG CẤP
  const login = (newToken: string): UserPayload | null => {
    try {
      const decodedUser = jwtDecode<UserPayload>(newToken);
      localStorage.setItem("accessToken", newToken);
      setUser(decodedUser);
      setToken(newToken);
      // (3) SỬA LỖI 3: Trả về thông tin user
      return decodedUser; 
    } catch (error) {
      console.error("Lỗi khi giải mã token:", error);
      // (4) SỬA LỖI 4: Trả về null nếu lỗi
      return null; 
    }
  };

  // (8) Hàm đăng xuất (đã nâng cấp để chuyển hướng)
  const logout = () => {
    localStorage.removeItem("accessToken");
    setUser(null);
    setToken(null);
    // Tải lại trang và đưa về trang chủ (nơi có form login)
    window.location.href = '/'; 
  };

  return (
    <AuthContext.Provider value={{ user, token, login, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
}

// (9) Hook tùy chỉnh (Giữ nguyên)
export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error("useAuth phải được dùng bên trong một AuthProvider");
  }
  return context;
}