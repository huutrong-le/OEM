import type { Config } from "tailwindcss";
import forms from "@tailwindcss/forms"; // (1) Import plugin 'forms'

const config: Config = {
  // (2) Định nghĩa file nào sẽ dùng Tailwind (quét thư mục 'app')
  content: [
    "./pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./components/**/*.{js,ts,jsx,tsx,mdx}",
    "./app/**/*.{js,ts,jsx,tsx,mdx}", 
  ],

  // (3) Kích hoạt Dark Mode
  darkMode: "class",

  // (4) Thêm "Theme" (chủ đề) tùy chỉnh từ file HTML mẫu
  theme: {
    extend: {
      colors: {
        "primary": "#2b6cee",
        "background-light": "#f6f6f8",
        "background-dark": "#101622",
        "success": "#28A745",
        "danger": "#DC3545",
        "warning": "#FFC107",
        "secondary-text": "#6C757D"
      },
      fontFamily: {
        "display": ["Inter", "sans-serif"]
      },
      borderRadius: {
        "DEFAULT": "0.25rem", 
        "lg": "0.5rem", 
        "xl": "0.75rem", 
        "full": "9999px"
      },
    },
  },
  
  // (5) Kích hoạt plugin 'forms' (đã cài ở Bước 1)
  plugins: [
    forms,
  ],
};
export default config;