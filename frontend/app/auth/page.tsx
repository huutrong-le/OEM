"use client";

import { useState, FormEvent } from "react";
import "./auth.css";
import { useAuth } from "../context/AuthContext";
import { useRouter } from "next/navigation"; // <-- (1) Thêm công cụ điều hướng
// import { UserPayload } from "../context/AuthContext"; // <-- (2) Import kiểu User
// Giả sử bạn có các icon, nếu không, có thể xóa các thẻ <i>
// import '@boxicons/css/boxicons.min.css'; 

export default function AuthPage() {
  const [isActive, setIsActive] = useState(false);
  const router = useRouter();

  // === State cho Form Đăng nhập ===
  const [loginUsername, setLoginUsername] = useState("");
  const [loginPassword, setLoginPassword] = useState("");

  // === State cho Form Đăng ký ===
  const [regUsername, setRegUsername] = useState("");
  const [regEmail, setRegEmail] = useState("");
  const [regPassword, setRegPassword] = useState("");

  // === State cho thông báo (lỗi hoặc thành công) ===
  const [message, setMessage] = useState("");

  // LẤY HÀM LOGIN TỪ CONTEXT
  const { login } = useAuth();

  // Lấy API URL từ file .env.local
  const API_URL = process.env.NEXT_PUBLIC_API_BASE_URL;

  // === Xử lý Submit Form Đăng nhập ===
  const handleLoginSubmit = async (e: FormEvent) => {
    e.preventDefault(); 
    setMessage("");

    console.log("Đang gọi API:", `${API_URL}/api/auth/login`);
    console.log("Username:", loginUsername, "Password:", loginPassword);

    try {
      const res = await fetch(`${API_URL}/api/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          username: loginUsername,
          password: loginPassword,
        }),
      });

      console.log("Response status:", res.status);
      console.log("Response ok:", res.ok);

      if (res.ok) {
        const data = await res.json();
        console.log("Data từ server:", data);

        if (!data?.accessToken) {
          setMessage("Đăng nhập thất bại: server không trả accessToken.");
          return;
        }

        if (!API_URL) {
          setMessage("Cấu hình API chưa đúng (NEXT_PUBLIC_API_BASE_URL).");
          return;
        }

        // Nếu login là hàm đồng bộ (AuthContext hiện trả UserPayload | null) thì không dùng await
        const user = login(data.accessToken);
        const roles = (user?.roles ?? data?.roles) ?? [];

        const path = getRedirectPath(roles);
        router.push(path);

      } else {
        const err = await res.json().catch(() => ({}));
        console.log("Lỗi từ server:", err);
        setMessage(`Đăng nhập thất bại: ${err.message ?? "Vui lòng thử lại."}`);
      }
    } catch (error) {
      console.error("Lỗi kết nối:", error);
      setMessage("Không thể kết nối đến server.");
    }
  };

  // === Xử lý Submit Form Đăng ký ===
  const handleRegisterSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setMessage("");

    try {
      const res = await fetch(`${API_URL}/api/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          username: regUsername,
          email: regEmail,
          password: regPassword,
        }),
      });

      if (res.ok) {
        setMessage("Đăng ký thành công! Vui lòng chuyển qua tab Đăng nhập.");
        setIsActive(false); // Tự động lật về form đăng nhập
      } else {
        const errorData = await res.json();
        setMessage(`Đăng ký thất bại: ${errorData.message || 'Lỗi không xác định'}`);
      }
    } catch (error) {
      setMessage("Không thể kết nối đến server.");
    }
  };

    // Hỗ trợ roles là string[] hoặc { name: string }[]
    const getRedirectPath = (roles: Array<string | { name?: string }>): string => {
      const normalized: string[] = (roles || []).map(r => typeof r === "string" ? r : (r.name ?? "") );
 
      if (normalized.includes("ROLE_EVM_STAFF") || normalized.includes("ROLE_ADMIN")) {
        return "/manufacturer";
      }
      if (normalized.includes("ROLE_SC_STAFF") || normalized.includes("ROLE_SC_TECHNICIAN")) {
        return "/service-center";
      }
      return "/";
    };


  return (
    <div className={`container ${isActive ? "active" : ""}`}>
      {/* Login Form */}
      <div className="form-box login">
        <form onSubmit={handleLoginSubmit}> {/* (1) Thêm onSubmit */}
          <h1>Login</h1>
          {/* Hiển thị thông báo */}
          {message && <div className="message">{message}</div>}
          
          <div className="input-box">
            <input
              type="text"
              placeholder="Username"
              required
              value={loginUsername} // (2) Kết nối State
              onChange={(e) => setLoginUsername(e.target.value)} // (3) Cập nhật State
            />
            <i className="bx bxs-user"></i>
          </div>
          <div className="input-box">
            <input
              type="password"
              placeholder="Password"
              required
              value={loginPassword} // (2)
              onChange={(e) => setLoginPassword(e.target.value)} // (3)
            />
            <i className="bx bxs-lock-alt"></i>
          </div>
          <div className="forgot-link">
            <a href="#">Forgot Password?</a>
          </div>
          <button type="submit" className="btn">
            Login
          </button>
        </form>
      </div>

      {/* Register Form */}
      <div className="form-box register">
        <form onSubmit={handleRegisterSubmit}> {/* (1) Thêm onSubmit */}
          <h1>Registration</h1>
          {/* Hiển thị thông báo (chỉ cho form register) */}
          {message && isActive && <div className="message">{message}</div>}

          <div className="input-box">
            <input
              type="text"
              placeholder="Username"
              required
              value={regUsername} // (2)
              onChange={(e) => setRegUsername(e.target.value)} // (3)
            />
            <i className="bx bxs-user"></i>
          </div>
          <div className="input-box">
            <input
              type="email"
              placeholder="Email"
              required
              value={regEmail} // (2)
              onChange={(e) => setRegEmail(e.target.value)} // (3)
            />
            <i className="bx bxs-envelope"></i>
          </div>
          <div className="input-box">
            <input
              type="password"
              placeholder="Password"
              required
              value={regPassword} // (2)
              onChange={(e) => setRegPassword(e.target.value)} // (3)
            />
            <i className="bx bxs-lock-alt"></i>
          </div>
          <button type="submit" className="btn">
            Register
          </button>
        </form>
      </div>

      {/* Toggle Panels (Giữ nguyên code của bạn) */}
      <div className="toggle-box">
        <div className="toggle-panel toggle-left">
          <h1>Hello, Welcome!</h1>
          <p>Don’t have an account?</p>
          <button className="btn" onClick={() => { setIsActive(true); setMessage(""); }}>
            Register
          </button>
        </div>

        <div className="toggle-panel toggle-right">
          <h1>Welcome Back!</h1>
          <p>Already have an account?</p>
          <button className="btn" onClick={() => { setIsActive(false); setMessage(""); }}>
            Login
          </button>
        </div>
      </div>
    </div>
  );
}