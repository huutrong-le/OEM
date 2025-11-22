"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "../../context/AuthContext";
import apiClient from "@/lib/apiClient";
import { AxiosError } from "axios";
import { WarrantyClaim, ClaimStatus } from "@/types/claim";

export default function ClaimsListPage() {
  const { user } = useAuth();
  const router = useRouter();

  // === State ===
  const [claims, setClaims] = useState<WarrantyClaim[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [filterStatus, setFilterStatus] = useState<string>("ALL");

  // === Load Claims ===
  const fetchClaims = async () => {
    try {
      setLoading(true);
      const response = await apiClient.get("/api/warranty-claims");
      // Backend returns paginated response: { content: [], totalElements, ... }
      const claims = response.data.content || response.data;
      setClaims(Array.isArray(claims) ? claims : []);
      setError(null);
    } catch (err) {
      if (err instanceof AxiosError) {
        setError(`Lỗi: ${err.response?.data?.message || err.message}`);
      } else {
        setError("Không thể tải danh sách yêu cầu bảo hành.");
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchClaims();
  }, []);

  // === Filter Claims ===
  const filteredClaims =
    filterStatus === "ALL"
      ? claims
      : claims.filter((claim) => claim.status === filterStatus);

  // === Format Functions ===
  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString("vi-VN", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
    });
  };

  const formatCurrency = (amount: number): string => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(amount);
  };

  // === Status Badge Component ===
  const StatusBadge = ({ status }: { status: ClaimStatus }) => {
    const statusConfig = {
      PENDING: {
        color: "bg-yellow-100 dark:bg-yellow-900/20 text-yellow-800 dark:text-yellow-300 border-yellow-200 dark:border-yellow-800",
        icon: "schedule",
        label: "Chờ Duyệt",
      },
      APPROVED: {
        color: "bg-green-100 dark:bg-green-900/20 text-green-800 dark:text-green-300 border-green-200 dark:border-green-800",
        icon: "check_circle",
        label: "Đã Duyệt",
      },
      REJECTED: {
        color: "bg-red-100 dark:bg-red-900/20 text-red-800 dark:text-red-300 border-red-200 dark:border-red-800",
        icon: "cancel",
        label: "Từ Chối",
      },
      PROCESSING: {
        color: "bg-blue-100 dark:bg-blue-900/20 text-blue-800 dark:text-blue-300 border-blue-200 dark:border-blue-800",
        icon: "hourglass_empty",
        label: "Đang Xử Lý",
      },
      COMPLETED: {
        color: "bg-gray-100 dark:bg-gray-900/20 text-gray-800 dark:text-gray-300 border-gray-200 dark:border-gray-800",
        icon: "done_all",
        label: "Hoàn Thành",
      },
    };

    const config = statusConfig[status];

    return (
      <span
        className={`inline-flex items-center gap-1 px-3 py-1 rounded-full text-xs font-semibold border ${config.color}`}
      >
        <span className="material-symbols-outlined text-sm">{config.icon}</span>
        {config.label}
      </span>
    );
  };

  // === Render ===
  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[400px]">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
          <p className="mt-4 text-gray-600 dark:text-gray-400">Đang tải dữ liệu...</p>
        </div>
      </div>
    );
  }

  return (
    <>
      {/* === PAGE HEADING === */}
      <div className="flex flex-wrap justify-between items-center gap-3 mb-8">
        <div>
          <h1 className="text-4xl font-black leading-tight tracking-tighter text-gray-900 dark:text-white">
            Quản Lý Yêu Cầu Bảo Hành
          </h1>
          <p className="text-gray-600 dark:text-gray-400 mt-1">
            Danh sách và theo dõi các yêu cầu bảo hành
          </p>
        </div>
        <button
          onClick={() => router.push("/admin/claims/new")}
          className="flex items-center gap-2 bg-primary text-white font-medium py-3 px-6 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary dark:focus:ring-offset-background-dark transition-colors"
        >
          <span className="material-symbols-outlined text-xl">add</span>
          <span>Tạo Yêu Cầu Mới</span>
        </button>
      </div>

      {/* === ERROR MESSAGE === */}
      {error && (
        <div className="mb-6 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg p-4">
          <div className="flex items-center gap-2">
            <span className="material-symbols-outlined text-red-600 dark:text-red-400">error</span>
            <p className="text-red-800 dark:text-red-300">{error}</p>
          </div>
        </div>
      )}

      {/* === FILTERS === */}
      <div className="mb-6 bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 p-4">
        <div className="flex flex-wrap items-center gap-3">
          <span className="text-sm font-medium text-gray-700 dark:text-gray-300">Lọc theo trạng thái:</span>
          <div className="flex flex-wrap gap-2">
            {["ALL", "PENDING", "APPROVED", "PROCESSING", "COMPLETED", "REJECTED"].map((status) => (
              <button
                key={status}
                onClick={() => setFilterStatus(status)}
                className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                  filterStatus === status
                    ? "bg-primary text-white"
                    : "bg-gray-100 dark:bg-gray-800 text-gray-700 dark:text-gray-300 hover:bg-gray-200 dark:hover:bg-gray-700"
                }`}
              >
                {status === "ALL" ? "Tất cả" : status}
              </button>
            ))}
          </div>
          <div className="ml-auto text-sm text-gray-600 dark:text-gray-400">
            Hiển thị: <span className="font-semibold">{filteredClaims.length}</span> / {claims.length}
          </div>
        </div>
      </div>

      {/* === CLAIMS TABLE === */}
      <div className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div className="p-6 border-b border-gray-200 dark:border-gray-800">
          <h2 className="text-xl font-bold text-gray-900 dark:text-white">
            Danh Sách Yêu Cầu ({filteredClaims.length})
          </h2>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="text-xs text-gray-700 dark:text-gray-400 uppercase bg-gray-50 dark:bg-gray-900 border-b border-gray-200 dark:border-gray-800">
              <tr>
                <th className="px-6 py-4 text-left font-semibold">ID</th>
                <th className="px-6 py-4 text-left font-semibold">VIN</th>
                <th className="px-6 py-4 text-left font-semibold">Mô Tả</th>
                <th className="px-6 py-4 text-right font-semibold">ODO</th>
                <th className="px-6 py-4 text-right font-semibold">Giá Trị</th>
                <th className="px-6 py-4 text-center font-semibold">Trạng Thái</th>
                <th className="px-6 py-4 text-left font-semibold">Ngày Tạo</th>
                <th className="px-6 py-4 text-center font-semibold">Thao Tác</th>
              </tr>
            </thead>
            <tbody>
              {filteredClaims.length === 0 ? (
                <tr>
                  <td colSpan={8} className="px-6 py-12 text-center text-gray-500 dark:text-gray-400">
                    <div className="flex flex-col items-center gap-3">
                      <span className="material-symbols-outlined text-5xl opacity-50">receipt_long</span>
                      <p>
                        {claims.length === 0
                          ? "Chưa có yêu cầu bảo hành nào"
                          : "Không tìm thấy yêu cầu nào với trạng thái này"}
                      </p>
                      {claims.length === 0 && (
                        <button
                          onClick={() => router.push("/admin/claims/new")}
                          className="text-primary hover:underline font-medium"
                        >
                          Tạo yêu cầu đầu tiên →
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ) : (
                filteredClaims.map((claim) => (
                  <tr
                    key={claim.id}
                    className="border-b border-gray-200 dark:border-gray-800 hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-colors"
                  >
                    <td className="px-6 py-4">
                      <div className="font-semibold text-gray-900 dark:text-white">#{claim.id}</div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="font-mono text-sm text-gray-700 dark:text-gray-300">{claim.vin}</div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="max-w-xs truncate text-gray-700 dark:text-gray-300" title={claim.description}>
                        {claim.description}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="text-gray-900 dark:text-white">
                        {claim.mileageAtIncident.toLocaleString("vi-VN")} km
                      </div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="font-semibold text-gray-900 dark:text-white">
                        {formatCurrency(claim.totalAmount)}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-center">
                      <StatusBadge status={claim.status} />
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-gray-700 dark:text-gray-300">{formatDate(claim.createdAt)}</div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex justify-center gap-2">
                        <button
                          onClick={() => router.push(`/admin/claims/${claim.id}`)}
                          className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
                          title="Xem chi tiết"
                        >
                          <span className="material-symbols-outlined text-base text-primary">visibility</span>
                        </button>
                        <button
                          className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
                          title="Chỉnh sửa"
                        >
                          <span className="material-symbols-outlined text-base text-gray-600 dark:text-gray-400">
                            edit
                          </span>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* === STATISTICS CARDS === */}
      {claims.length > 0 && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4 mt-6">
          {Object.entries({
            PENDING: { label: "Chờ Duyệt", color: "yellow" },
            APPROVED: { label: "Đã Duyệt", color: "green" },
            PROCESSING: { label: "Đang Xử Lý", color: "blue" },
            COMPLETED: { label: "Hoàn Thành", color: "gray" },
            REJECTED: { label: "Từ Chối", color: "red" },
          }).map(([status, config]) => {
            const count = claims.filter((c) => c.status === status).length;
            return (
              <div
                key={status}
                className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 p-4"
              >
                <div className="text-sm text-gray-600 dark:text-gray-400 mb-1">{config.label}</div>
                <div className="text-2xl font-bold text-gray-900 dark:text-white">{count}</div>
              </div>
            );
          })}
        </div>
      )}
    </>
  );
}
