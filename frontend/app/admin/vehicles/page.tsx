"use client";

import { useEffect, useState, FormEvent } from "react";
import { useAuth } from "../../context/AuthContext";
import apiClient from "@/lib/apiClient";
import { API_ENDPOINTS } from "@/lib/apiConstants";
import { toast } from "@/lib/toast";
import { validateVIN, validateLicensePlate, validateMileage, validateDate, validateTextField } from "@/lib/validation";
import { AxiosError } from "axios";
import { Vehicle, VehicleRequest, VehicleFormData } from "@/types/vehicle";

export default function VehicleManagementPage() {
  const { user } = useAuth();

  // === State cho Bảng Vehicles ===
  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // === State cho Modal Form Thêm Xe ===
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [formData, setFormData] = useState<VehicleFormData>({
    vin: "",
    licensePlate: "",
    ownerName: "",
    currentMileage: "",
    purchaseDate: "",
  });
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [formMessage, setFormMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // === (1) Load danh sách xe ===
  const fetchVehicles = async () => {
    try {
      setLoading(true);
      const response = await apiClient.get(API_ENDPOINTS.VEHICLES.BASE);
      setVehicles(response.data);
      setError(null);
    } catch (err) {
      const errorMessage = err instanceof AxiosError 
        ? err.response?.data?.message || err.message 
        : "Không thể tải danh sách xe.";
      setError(errorMessage);
      toast.error(`Lỗi tải dữ liệu: ${errorMessage}`);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchVehicles();
  }, []);

  // === (2) Validate Form - Using centralized validation utils ===
  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};

    // VIN validation
    const vinResult = validateVIN(formData.vin);
    if (!vinResult.isValid && vinResult.error) {
      errors.vin = vinResult.error;
    }

    // License Plate validation
    const plateResult = validateLicensePlate(formData.licensePlate);
    if (!plateResult.isValid && plateResult.error) {
      errors.licensePlate = plateResult.error;
    }

    // Owner Name validation
    const ownerResult = validateTextField(formData.ownerName, {
      required: true,
      minLength: 2,
      maxLength: 100
    });
    if (!ownerResult.isValid && ownerResult.error) {
      errors.ownerName = ownerResult.error;
    }

    // Mileage validation - phải > 0 (không chấp nhận 0)
    const mileageResult = validateMileage(formData.currentMileage, {
      required: true,
      min: 0,
      allowZero: true // Allow 0 for new vehicles
    });
    if (!mileageResult.isValid && mileageResult.error) {
      errors.currentMileage = mileageResult.error;
    }

    // Purchase Date validation - không được là tương lai
    const dateResult = validateDate(formData.purchaseDate, {
      required: true,
      allowFuture: false
    });
    if (!dateResult.isValid && dateResult.error) {
      errors.purchaseDate = dateResult.error;
    }

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  // === (3) Handle Form Submit ===
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setFormMessage(null);

    if (!validateForm()) {
      toast.warning("Vui lòng kiểm tra lại thông tin");
      return;
    }

    setIsSubmitting(true);

    try {
      const requestData: VehicleRequest = {
        vin: formData.vin.toUpperCase().trim(),
        licensePlate: formData.licensePlate.trim(),
        ownerName: formData.ownerName.trim(),
        currentMileage: parseFloat(formData.currentMileage), // Backend expects Double
        purchaseDate: formData.purchaseDate, // ISO format YYYY-MM-DD for LocalDate
      };

      await apiClient.post(API_ENDPOINTS.VEHICLES.BASE, requestData);

      // Success notification
      toast.success("Thêm xe thành công!");
      setFormMessage("Thêm xe thành công!");

      // Reset form
      setFormData({
        vin: "",
        licensePlate: "",
        ownerName: "",
        currentMileage: "",
        purchaseDate: "",
      });
      setFormErrors({});

      // Reload danh sách
      await fetchVehicles();

      // Đóng modal sau 1.5s
      setTimeout(() => {
        setIsModalOpen(false);
        setFormMessage(null);
      }, 1500);
    } catch (err) {
      const errorMessage = err instanceof AxiosError
        ? err.response?.data?.message || err.message
        : "Đã xảy ra lỗi không xác định.";
      
      setFormMessage(`Lỗi: ${errorMessage}`);
      toast.error(`Không thể thêm xe: ${errorMessage}`);
    } finally {
      setIsSubmitting(false);
    }
  };

  // === (4) Handle Input Change ===
  const handleInputChange = (field: keyof VehicleFormData, value: string) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
    // Xóa lỗi của field đang được sửa
    if (formErrors[field]) {
      setFormErrors((prev) => ({ ...prev, [field]: "" }));
    }
  };

  // === (5) Format Date for Display ===
  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString("vi-VN");
  };

  // === (6) Format Number with Thousand Separator ===
  const formatMileage = (mileage: number) => {
    return mileage.toLocaleString("vi-VN");
  };

  // === (7) Render ===
  if (loading && vehicles.length === 0) {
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
            Quản Lý Xe
          </h1>
          <p className="text-gray-600 dark:text-gray-400 mt-1">
            Danh sách và quản lý thông tin xe trong hệ thống
          </p>
        </div>
        <button
          onClick={() => setIsModalOpen(true)}
          className="flex items-center gap-2 bg-primary text-white font-medium py-3 px-6 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary dark:focus:ring-offset-background-dark transition-colors"
        >
          <span className="material-symbols-outlined text-xl">add</span>
          <span>Thêm Xe Mới</span>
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

      {/* === VEHICLES TABLE === */}
      <div className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 overflow-hidden">
        <div className="p-6 border-b border-gray-200 dark:border-gray-800">
          <h2 className="text-xl font-bold text-gray-900 dark:text-white">
            Danh Sách Xe ({vehicles.length})
          </h2>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="text-xs text-gray-700 dark:text-gray-400 uppercase bg-gray-50 dark:bg-gray-900 border-b border-gray-200 dark:border-gray-800">
              <tr>
                <th className="px-6 py-4 text-left font-semibold">VIN</th>
                <th className="px-6 py-4 text-left font-semibold">Biển Số</th>
                <th className="px-6 py-4 text-left font-semibold">Chủ Sở Hữu</th>
                <th className="px-6 py-4 text-right font-semibold">ODO (km)</th>
                <th className="px-6 py-4 text-left font-semibold">Ngày Mua</th>
                <th className="px-6 py-4 text-center font-semibold">Thao Tác</th>
              </tr>
            </thead>
            <tbody>
              {vehicles.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-6 py-12 text-center text-gray-500 dark:text-gray-400">
                    <div className="flex flex-col items-center gap-3">
                      <span className="material-symbols-outlined text-5xl opacity-50">directions_car</span>
                      <p>Chưa có xe nào trong hệ thống</p>
                      <button
                        onClick={() => setIsModalOpen(true)}
                        className="text-primary hover:underline font-medium"
                      >
                        Thêm xe đầu tiên →
                      </button>
                    </div>
                  </td>
                </tr>
              ) : (
                vehicles.map((vehicle) => (
                  <tr
                    key={vehicle.id}
                    className="border-b border-gray-200 dark:border-gray-800 hover:bg-gray-50 dark:hover:bg-gray-800/50 transition-colors"
                  >
                    <td className="px-6 py-4">
                      <div className="font-mono font-semibold text-gray-900 dark:text-white">
                        {vehicle.vin}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="font-medium text-gray-900 dark:text-white">
                        {vehicle.licensePlate}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-gray-700 dark:text-gray-300">{vehicle.ownerName}</div>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="font-medium text-gray-900 dark:text-white">
                        {formatMileage(vehicle.currentMileage)}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-gray-700 dark:text-gray-300">
                        {formatDate(vehicle.purchaseDate)}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex justify-center gap-2">
                        <button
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

      {/* === MODAL FORM THÊM XE === */}
      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
          <div className="bg-white dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-800 w-full max-w-2xl max-h-[90vh] overflow-y-auto shadow-2xl">
            {/* Modal Header */}
            <div className="flex justify-between items-center p-6 border-b border-gray-200 dark:border-gray-800 sticky top-0 bg-white dark:bg-gray-900 z-10">
              <div>
                <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Thêm Xe Mới</h2>
                <p className="text-sm text-gray-600 dark:text-gray-400 mt-1">
                  Nhập thông tin xe vào hệ thống
                </p>
              </div>
              <button
                onClick={() => {
                  setIsModalOpen(false);
                  setFormData({
                    vin: "",
                    licensePlate: "",
                    ownerName: "",
                    currentMileage: "",
                    purchaseDate: "",
                  });
                  setFormErrors({});
                  setFormMessage(null);
                }}
                className="p-2 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors"
                disabled={isSubmitting}
              >
                <span className="material-symbols-outlined text-base">close</span>
              </button>
            </div>

            {/* Modal Body */}
            <form onSubmit={handleSubmit} className="p-6">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* VIN */}
                <div className="md:col-span-2">
                  <label className="flex flex-col">
                    <div className="flex items-center gap-2 pb-2">
                      <span className="text-sm font-semibold text-gray-900 dark:text-white">
                        VIN (Vehicle Identification Number)
                      </span>
                      <span className="text-red-500">*</span>
                    </div>
                    <input
                      className={`form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm font-mono uppercase ${
                        formErrors.vin
                          ? "border-red-500 focus:ring-red-500/50"
                          : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                      }`}
                      placeholder="Nhập 17 ký tự VIN (vd: 1HGBH41JXMN109186)"
                      value={formData.vin}
                      onChange={(e) => handleInputChange("vin", e.target.value.toUpperCase())}
                      maxLength={17}
                      disabled={isSubmitting}
                    />
                    {formErrors.vin && (
                      <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                        <span className="material-symbols-outlined text-sm">error</span>
                        {formErrors.vin}
                      </p>
                    )}
                    <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                      {formData.vin.length}/17 ký tự
                    </p>
                  </label>
                </div>

                {/* License Plate */}
                <div>
                  <label className="flex flex-col">
                    <div className="flex items-center gap-2 pb-2">
                      <span className="text-sm font-semibold text-gray-900 dark:text-white">
                        Biển Số Xe
                      </span>
                      <span className="text-red-500">*</span>
                    </div>
                    <input
                      className={`form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm ${
                        formErrors.licensePlate
                          ? "border-red-500 focus:ring-red-500/50"
                          : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                      }`}
                      placeholder="Vd: 30A-12345"
                      value={formData.licensePlate}
                      onChange={(e) => handleInputChange("licensePlate", e.target.value)}
                      disabled={isSubmitting}
                    />
                    {formErrors.licensePlate && (
                      <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                        <span className="material-symbols-outlined text-sm">error</span>
                        {formErrors.licensePlate}
                      </p>
                    )}
                  </label>
                </div>

                {/* Owner Name */}
                <div>
                  <label className="flex flex-col">
                    <div className="flex items-center gap-2 pb-2">
                      <span className="text-sm font-semibold text-gray-900 dark:text-white">
                        Chủ Sở Hữu
                      </span>
                      <span className="text-red-500">*</span>
                    </div>
                    <input
                      className={`form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm ${
                        formErrors.ownerName
                          ? "border-red-500 focus:ring-red-500/50"
                          : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                      }`}
                      placeholder="Tên chủ xe"
                      value={formData.ownerName}
                      onChange={(e) => handleInputChange("ownerName", e.target.value)}
                      disabled={isSubmitting}
                    />
                    {formErrors.ownerName && (
                      <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                        <span className="material-symbols-outlined text-sm">error</span>
                        {formErrors.ownerName}
                      </p>
                    )}
                  </label>
                </div>

                {/* Current Mileage */}
                <div>
                  <label className="flex flex-col">
                    <div className="flex items-center gap-2 pb-2">
                      <span className="text-sm font-semibold text-gray-900 dark:text-white">
                        ODO Hiện Tại (km)
                      </span>
                      <span className="text-red-500">*</span>
                    </div>
                    <input
                      className={`form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm ${
                        formErrors.currentMileage
                          ? "border-red-500 focus:ring-red-500/50"
                          : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                      }`}
                      type="number"
                      placeholder="0"
                      min="0"
                      step="0.1"
                      value={formData.currentMileage}
                      onChange={(e) => handleInputChange("currentMileage", e.target.value)}
                      disabled={isSubmitting}
                    />
                    {formErrors.currentMileage && (
                      <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                        <span className="material-symbols-outlined text-sm">error</span>
                        {formErrors.currentMileage}
                      </p>
                    )}
                  </label>
                </div>

                {/* Purchase Date */}
                <div>
                  <label className="flex flex-col">
                    <div className="flex items-center gap-2 pb-2">
                      <span className="text-sm font-semibold text-gray-900 dark:text-white">
                        Ngày Mua
                      </span>
                      <span className="text-red-500">*</span>
                    </div>
                    <input
                      className={`form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm ${
                        formErrors.purchaseDate
                          ? "border-red-500 focus:ring-red-500/50"
                          : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                      }`}
                      type="date"
                      max={new Date().toISOString().split("T")[0]}
                      value={formData.purchaseDate}
                      onChange={(e) => handleInputChange("purchaseDate", e.target.value)}
                      disabled={isSubmitting}
                    />
                    {formErrors.purchaseDate && (
                      <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                        <span className="material-symbols-outlined text-sm">error</span>
                        {formErrors.purchaseDate}
                      </p>
                    )}
                  </label>
                </div>
              </div>

              {/* Form Message */}
              {formMessage && (
                <div
                  className={`mt-6 p-4 rounded-lg flex items-center gap-2 ${
                    formMessage.includes("thành công")
                      ? "bg-green-50 dark:bg-green-900/20 text-green-800 dark:text-green-300 border border-green-200 dark:border-green-800"
                      : "bg-red-50 dark:bg-red-900/20 text-red-800 dark:text-red-300 border border-red-200 dark:border-red-800"
                  }`}
                >
                  <span className="material-symbols-outlined text-xl">
                    {formMessage.includes("thành công") ? "check_circle" : "error"}
                  </span>
                  <p className="text-sm font-medium">{formMessage}</p>
                </div>
              )}

              {/* Form Actions */}
              <div className="flex gap-3 mt-8 pt-6 border-t border-gray-200 dark:border-gray-800">
                <button
                  type="button"
                  onClick={() => {
                    setIsModalOpen(false);
                    setFormData({
                      vin: "",
                      licensePlate: "",
                      ownerName: "",
                      currentMileage: "",
                      purchaseDate: "",
                    });
                    setFormErrors({});
                    setFormMessage(null);
                  }}
                  className="flex-1 bg-gray-100 dark:bg-gray-800 text-gray-700 dark:text-gray-300 font-medium py-3 px-4 rounded-lg hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors"
                  disabled={isSubmitting}
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  className="flex-1 bg-primary text-white font-medium py-3 px-4 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary disabled:opacity-50 disabled:cursor-not-allowed transition-colors flex items-center justify-center gap-2"
                  disabled={isSubmitting}
                >
                  {isSubmitting ? (
                    <>
                      <div className="inline-block animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                      <span>Đang lưu...</span>
                    </>
                  ) : (
                    <>
                      <span className="material-symbols-outlined text-xl">save</span>
                      <span>Lưu Thông Tin</span>
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
