# === Giai đoạn 1: Build (Cài đặt và Build) ===
# (SỬA LỖI PHIÊN BẢN): Dùng Node.js 20 (thay vì 18)
FROM node:20-alpine AS build

WORKDIR /app

# Sao chép package.json và cài đặt dependency
COPY package.json package-lock.json ./
RUN npm install

# Sao chép toàn bộ code và build
COPY . .
# (QUAN TRỌNG) Nhận API_URL từ docker-compose
ARG NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
ENV NEXT_PUBLIC_API_BASE_URL=${NEXT_PUBLIC_API_BASE_URL}

RUN npm run build

# === Giai đoạn 2: Run (Chạy Production) ===
# (Dùng Node.js 20)
FROM node:20-alpine

WORKDIR /app

# Sao chép các file build từ giai đoạn 1
COPY --from=build /app/.next ./.next
COPY --from=build /app/public ./public
COPY --from=build /app/package.json .
COPY --from=build /app/next.config.ts .

# Cài đặt (chỉ) các dependency cần thiết cho production
RUN npm install --omit=dev

EXPOSE 3000

# Lệnh chạy server (chế độ production)
CMD ["npm", "start"]