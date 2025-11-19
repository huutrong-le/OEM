import type { Metadata } from "next";
import { Inter } from "next/font/google";
import "./globals.css";

// (1) Import AuthProvider
import { AuthProvider } from "./context/AuthContext"; 

const inter = Inter({
  subsets: ["latin"],
  weight: ["400", "500", "600", "700", "900"], 
  display: "swap"
});

export const metadata: Metadata = {
  title: "EV Warranty App",
  description: "Quản lý bảo hành xe điện",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" className={inter.className}>
      <head>
        {/* Material Symbols vẫn phải dùng link */}
        <link
          href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined&display=swap"
          rel="stylesheet"
        />
      </head>
      <body>
        <AuthProvider>{children}</AuthProvider>
      </body>
    </html>
  );
}