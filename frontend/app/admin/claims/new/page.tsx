"use client";

import { useState, FormEvent } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "../../../context/AuthContext";
import apiClient from "@/lib/apiClient";
import { AxiosError } from "axios";
import { CreateClaimRequest, ClaimFormData, PartFormData } from "@/types/claim";
import { Vehicle } from "@/types/vehicle";

export default function NewClaimPage() {
  const { user } = useAuth();
  const router = useRouter();

  // === State cho Form Thông Tin Chung ===
  const [formData, setFormData] = useState<ClaimFormData>({
    vin: "",
    mileageAtIncident: "",
    description: "",
  });

  // === State cho Vehicle Check ===
  const [vehicleInfo, setVehicleInfo] = useState<Vehicle | null>(null);
  const [checkingVIN, setCheckingVIN] = useState(false);
  const [vinError, setVinError] = useState<string | null>(null);

  // === State cho Danh Sách Linh Kiện (Dynamic Array) ===
  const [parts, setParts] = useState<PartFormData[]>([
    {
      id: crypto.randomUUID(),
      partCode: "",
      partName: "",
      quantity: "",
      unitPrice: "",
    },
  ]);

  // === State cho Form Validation & Submission ===
  const [formErrors, setFormErrors] = useState<Record<string, string>>({});
  const [partErrors, setPartErrors] = useState<Record<string, Record<string, string>>>({});
  const [formMessage, setFormMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // === (1) Check VIN - Lấy thông tin xe ===
  const handleCheckVIN = async () => {
    if (!formData.vin.trim()) {
      setVinError("Vui lòng nhập VIN");
      return;
    }

    if (formData.vin.length !== 17) {
      setVinError("VIN phải có đúng 17 ký tự");
      return;
    }

    setCheckingVIN(true);
    setVinError(null);
    setVehicleInfo(null);

    try {
      // Gọi API để lấy thông tin xe theo VIN
      const response = await apiClient.get(`/vehicles/vin/${formData.vin}`);
      setVehicleInfo(response.data);
      setVinError(null);
    } catch (err) {
      if (err instanceof AxiosError) {
        if (err.response?.status === 404) {
          setVinError("Không tìm thấy xe với VIN này trong hệ thống");
        } else {
          setVinError(`Lỗi: ${err.response?.data?.message || err.message}`);
        }
      } else {
        setVinError("Đã xảy ra lỗi khi kiểm tra VIN");
      }
      setVehicleInfo(null);
    } finally {
      setCheckingVIN(false);
    }
  };

  // === (2) Handle Input Change - Form Chính ===
  const handleInputChange = (field: keyof ClaimFormData, value: string) => {
    setFormData((prev) => ({ ...prev, [field]: value }));
    
    // Xóa VIN error khi user thay đổi VIN
    if (field === "vin") {
      setVinError(null);
      setVehicleInfo(null);
    }
    
    // Xóa error của field đang được sửa
    if (formErrors[field]) {
      setFormErrors((prev) => ({ ...prev, [field]: "" }));
    }
  };

  // === (3) Handle Part Change - Form Linh Kiện ===
  const handlePartChange = (partId: string, field: keyof Omit<PartFormData, "id">, value: string) => {
    setParts((prev) =>
      prev.map((part) =>
        part.id === partId ? { ...part, [field]: value } : part
      )
    );

    // Xóa error của field đang được sửa
    if (partErrors[partId]?.[field]) {
      setPartErrors((prev) => ({
        ...prev,
        [partId]: { ...prev[partId], [field]: "" },
      }));
    }
  };

  // === (4) Add New Part Row ===
  const handleAddPart = () => {
    setParts((prev) => [
      ...prev,
      {
        id: crypto.randomUUID(),
        partCode: "",
        partName: "",
        quantity: "",
        unitPrice: "",
      },
    ]);
  };

  // === (5) Remove Part Row ===
  const handleRemovePart = (partId: string) => {
    if (parts.length <= 1) {
      alert("Phải có ít nhất một linh kiện!");
      return;
    }
    setParts((prev) => prev.filter((part) => part.id !== partId));
    // Xóa errors của part này
    setPartErrors((prev) => {
      const newErrors = { ...prev };
      delete newErrors[partId];
      return newErrors;
    });
  };

  // === (6) Validate Form ===
  const validateForm = (): boolean => {
    const errors: Record<string, string> = {};
    const pErrors: Record<string, Record<string, string>> = {};

    // Validate VIN
    if (!formData.vin.trim()) {
      errors.vin = "VIN không được để trống";
    } else if (formData.vin.length !== 17) {
      errors.vin = "VIN phải có đúng 17 ký tự";
    }

    // Validate Mileage
    const mileage = parseFloat(formData.mileageAtIncident);
    if (!formData.mileageAtIncident) {
      errors.mileageAtIncident = "ODO không được để trống";
    } else if (isNaN(mileage) || mileage <= 0) {
      errors.mileageAtIncident = "ODO phải là số dương";
    } else if (vehicleInfo && mileage < vehicleInfo.currentMileage) {
      errors.mileageAtIncident = `ODO phải lớn hơn hoặc bằng ODO hiện tại của xe (${vehicleInfo.currentMileage} km)`;
    }

    // Validate Description
    if (!formData.description.trim()) {
      errors.description = "Mô tả lỗi không được để trống";
    } else if (formData.description.trim().length < 10) {
      errors.description = "Mô tả phải có ít nhất 10 ký tự";
    }

    // Validate Parts
    let hasPartError = false;
    parts.forEach((part) => {
      const partError: Record<string, string> = {};

      if (!part.partCode.trim()) {
        partError.partCode = "Mã linh kiện không được để trống";
        hasPartError = true;
      }

      if (!part.partName.trim()) {
        partError.partName = "Tên linh kiện không được để trống";
        hasPartError = true;
      }

      const quantity = parseInt(part.quantity);
      if (!part.quantity) {
        partError.quantity = "Số lượng không được để trống";
        hasPartError = true;
      } else if (isNaN(quantity) || quantity <= 0) {
        partError.quantity = "Số lượng phải là số nguyên dương";
        hasPartError = true;
      }

      const unitPrice = parseFloat(part.unitPrice);
      if (!part.unitPrice) {
        partError.unitPrice = "Đơn giá không được để trống";
        hasPartError = true;
      } else if (isNaN(unitPrice) || unitPrice < 0) {
        partError.unitPrice = "Đơn giá phải là số không âm";
        hasPartError = true;
      }

      if (Object.keys(partError).length > 0) {
        pErrors[part.id] = partError;
      }
    });

    setFormErrors(errors);
    setPartErrors(pErrors);

    return Object.keys(errors).length === 0 && !hasPartError;
  };

  // === (7) Handle Submit ===
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setFormMessage(null);

    if (!validateForm()) {
      setFormMessage("Vui lòng kiểm tra lại thông tin");
      return;
    }

    setIsSubmitting(true);

    try {
      // ⚠️ TEMPORARY: Build request data matching Java CreateClaimRequest DTO
      const requestData: CreateClaimRequest = {
        vin: formData.vin.toUpperCase().trim(),
        mileageAtIncident: parseFloat(formData.mileageAtIncident), // Backend: Double
        description: formData.description.trim(),
        parts: parts.map((part) => ({
          partCode: part.partCode.trim(),
          partName: part.partName.trim(),
          quantity: parseInt(part.quantity),           // Backend: Integer
          unitPrice: parseFloat(part.unitPrice),       // Backend: BigDecimal
        })),
      };

      // ⚠️ DEBUG: Log JSON data to console (TEMPORARY - Remove after verification)
      console.log("=== JSON DATA TO BE SENT TO BACKEND ===");
      console.log(JSON.stringify(requestData, null, 2));
      console.log("========================================");

      // ⚠️ TEMPORARY: Comment out actual API call for debugging
      // await apiClient.post("/api/warranty-claims", requestData);

      setFormMessage("✅ Đã in JSON ra Console! Mở Developer Tools (F12) để xem.");

      // ⚠️ TEMPORARY: Don't redirect, just show success message
      // setTimeout(() => {
      //   router.push("/admin/claims");
      // }, 2000);
    } catch (err) {
      if (err instanceof AxiosError) {
        setFormMessage(`Lỗi: ${err.response?.data?.message || err.message}`);
      } else {
        setFormMessage("Đã xảy ra lỗi không xác định.");
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  // === (8) Calculate Total ===
  const calculateTotal = (): number => {
    return parts.reduce((total, part) => {
      const quantity = parseInt(part.quantity) || 0;
      const unitPrice = parseFloat(part.unitPrice) || 0;
      return total + quantity * unitPrice;
    }, 0);
  };

  // === (9) Format Currency ===
  const formatCurrency = (amount: number): string => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(amount);
  };

  return (
    <>
      {/* === PAGE HEADING === */}
      <div className="flex flex-wrap justify-between items-center gap-3 mb-8">
        <div>
          <h1 className="text-4xl font-black leading-tight tracking-tighter text-gray-900 dark:text-white">
            Tạo Yêu Cầu Bảo Hành Mới
          </h1>
          <p className="text-gray-600 dark:text-gray-400 mt-1">
            Nhập thông tin xe và linh kiện cần bảo hành
          </p>
        </div>
        <button
          onClick={() => router.back()}
          className="flex items-center gap-2 bg-gray-100 dark:bg-gray-800 text-gray-700 dark:text-gray-300 font-medium py-3 px-6 rounded-lg hover:bg-gray-200 dark:hover:bg-gray-700 transition-colors"
        >
          <span className="material-symbols-outlined text-xl">arrow_back</span>
          <span>Quay Lại</span>
        </button>
      </div>

      {/* === MAIN FORM === */}
      <form onSubmit={handleSubmit}>
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* === LEFT COLUMN: Vehicle Information === */}
          <div className="lg:col-span-1">
            <div className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 p-6 sticky top-6">
              <h2 className="text-xl font-bold text-gray-900 dark:text-white mb-6 flex items-center gap-2">
                <span className="material-symbols-outlined text-primary">directions_car</span>
                Thông Tin Xe
              </h2>

              {/* VIN Input with Check Button */}
              <div className="mb-6">
                <label className="flex flex-col">
                  <div className="flex items-center gap-2 pb-2">
                    <span className="text-sm font-semibold text-gray-900 dark:text-white">VIN</span>
                    <span className="text-red-500">*</span>
                  </div>
                  <div className="flex gap-2">
                    <input
                      className={`form-input flex-1 min-w-0 resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm font-mono uppercase ${
                        formErrors.vin || vinError
                          ? "border-red-500 focus:ring-red-500/50"
                          : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                      }`}
                      placeholder="17 ký tự VIN"
                      value={formData.vin}
                      onChange={(e) => handleInputChange("vin", e.target.value.toUpperCase())}
                      maxLength={17}
                      disabled={isSubmitting}
                    />
                    <button
                      type="button"
                      onClick={handleCheckVIN}
                      disabled={checkingVIN || isSubmitting}
                      className="bg-primary text-white px-4 rounded-lg hover:bg-primary/90 focus:outline-none focus:ring-2 focus:ring-primary disabled:opacity-50 disabled:cursor-not-allowed transition-colors whitespace-nowrap"
                    >
                      {checkingVIN ? (
                        <div className="inline-block animate-spin rounded-full h-5 w-5 border-b-2 border-white"></div>
                      ) : (
                        "Kiểm tra"
                      )}
                    </button>
                  </div>
                  {(formErrors.vin || vinError) && (
                    <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                      <span className="material-symbols-outlined text-sm">error</span>
                      {formErrors.vin || vinError}
                    </p>
                  )}
                </label>
              </div>

              {/* Vehicle Info Display */}
              {vehicleInfo && (
                <div className="mb-6 p-4 bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 rounded-lg">
                  <div className="flex items-center gap-2 mb-3">
                    <span className="material-symbols-outlined text-green-600 dark:text-green-400">check_circle</span>
                    <h3 className="font-semibold text-green-800 dark:text-green-300">Thông Tin Xe</h3>
                  </div>
                  <div className="space-y-2 text-sm">
                    <div className="flex justify-between">
                      <span className="text-gray-600 dark:text-gray-400">Biển số:</span>
                      <span className="font-medium text-gray-900 dark:text-white">{vehicleInfo.licensePlate}</span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-gray-600 dark:text-gray-400">Chủ xe:</span>
                      <span className="font-medium text-gray-900 dark:text-white">{vehicleInfo.ownerName}</span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-gray-600 dark:text-gray-400">ODO hiện tại:</span>
                      <span className="font-medium text-gray-900 dark:text-white">
                        {vehicleInfo.currentMileage.toLocaleString("vi-VN")} km
                      </span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-gray-600 dark:text-gray-400">Ngày mua:</span>
                      <span className="font-medium text-gray-900 dark:text-white">
                        {new Date(vehicleInfo.purchaseDate).toLocaleDateString("vi-VN")}
                      </span>
                    </div>
                  </div>
                </div>
              )}

              {/* Mileage at Incident */}
              <div className="mb-6">
                <label className="flex flex-col">
                  <div className="flex items-center gap-2 pb-2">
                    <span className="text-sm font-semibold text-gray-900 dark:text-white">ODO Khi Xảy Ra Sự Cố (km)</span>
                    <span className="text-red-500">*</span>
                  </div>
                  <input
                    className={`form-input w-full resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-12 px-4 text-sm ${
                      formErrors.mileageAtIncident
                        ? "border-red-500 focus:ring-red-500/50"
                        : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                    }`}
                    type="number"
                    placeholder="0"
                    min="0"
                    step="0.1"
                    value={formData.mileageAtIncident}
                    onChange={(e) => handleInputChange("mileageAtIncident", e.target.value)}
                    disabled={isSubmitting}
                  />
                  {formErrors.mileageAtIncident && (
                    <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                      <span className="material-symbols-outlined text-sm">error</span>
                      {formErrors.mileageAtIncident}
                    </p>
                  )}
                </label>
              </div>

              {/* Description */}
              <div className="mb-6">
                <label className="flex flex-col">
                  <div className="flex items-center gap-2 pb-2">
                    <span className="text-sm font-semibold text-gray-900 dark:text-white">Mô Tả Lỗi</span>
                    <span className="text-red-500">*</span>
                  </div>
                  <textarea
                    className={`form-textarea w-full resize-none overflow-hidden rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 px-4 py-3 text-sm min-h-[120px] ${
                      formErrors.description
                        ? "border-red-500 focus:ring-red-500/50"
                        : "border-gray-300 dark:border-gray-700 focus:ring-primary/50 focus:border-primary"
                    }`}
                    placeholder="Mô tả chi tiết lỗi hoặc sự cố của xe..."
                    value={formData.description}
                    onChange={(e) => handleInputChange("description", e.target.value)}
                    disabled={isSubmitting}
                    rows={5}
                  />
                  {formErrors.description && (
                    <p className="text-xs text-red-500 mt-1 flex items-center gap-1">
                      <span className="material-symbols-outlined text-sm">error</span>
                      {formErrors.description}
                    </p>
                  )}
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                    {formData.description.length} ký tự (tối thiểu 10)
                  </p>
                </label>
              </div>

              {/* Total Amount Display */}
              <div className="pt-6 border-t border-gray-200 dark:border-gray-800">
                <div className="flex justify-between items-center">
                  <span className="text-sm font-semibold text-gray-700 dark:text-gray-300">Tổng Giá Trị:</span>
                  <span className="text-2xl font-bold text-primary">{formatCurrency(calculateTotal())}</span>
                </div>
              </div>
            </div>
          </div>

          {/* === RIGHT COLUMN: Parts List === */}
          <div className="lg:col-span-2">
            <div className="bg-white dark:bg-gray-900/50 rounded-xl border border-gray-200 dark:border-gray-800 p-6">
              <div className="flex justify-between items-center mb-6">
                <h2 className="text-xl font-bold text-gray-900 dark:text-white flex items-center gap-2">
                  <span className="material-symbols-outlined text-primary">build</span>
                  Danh Sách Linh Kiện Hỏng
                </h2>
                <button
                  type="button"
                  onClick={handleAddPart}
                  disabled={isSubmitting}
                  className="flex items-center gap-2 bg-primary text-white font-medium py-2 px-4 rounded-lg hover:bg-primary/90 transition-colors disabled:opacity-50"
                >
                  <span className="material-symbols-outlined text-lg">add</span>
                  <span>Thêm Linh Kiện</span>
                </button>
              </div>

              {/* Parts Table */}
              <div className="space-y-4">
                {parts.map((part, index) => (
                  <div
                    key={part.id}
                    className="p-4 bg-gray-50 dark:bg-gray-800/50 rounded-lg border border-gray-200 dark:border-gray-700"
                  >
                    <div className="flex justify-between items-start mb-3">
                      <h3 className="font-semibold text-gray-900 dark:text-white">Linh kiện #{index + 1}</h3>
                      {parts.length > 1 && (
                        <button
                          type="button"
                          onClick={() => handleRemovePart(part.id)}
                          disabled={isSubmitting}
                          className="p-1 rounded-lg hover:bg-red-100 dark:hover:bg-red-900/20 text-red-600 dark:text-red-400 transition-colors"
                          title="Xóa linh kiện"
                        >
                          <span className="material-symbols-outlined text-xl">delete</span>
                        </button>
                      )}
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      {/* Part Code */}
                      <div>
                        <label className="flex flex-col">
                          <div className="flex items-center gap-2 pb-2">
                            <span className="text-sm font-medium text-gray-700 dark:text-gray-300">Mã Linh Kiện</span>
                            <span className="text-red-500">*</span>
                          </div>
                          <input
                            className={`form-input w-full rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-10 px-3 text-sm ${
                              partErrors[part.id]?.partCode
                                ? "border-red-500 focus:ring-red-500/50"
                                : "border-gray-300 dark:border-gray-700 focus:ring-primary/50"
                            }`}
                            placeholder="VD: ENG-001"
                            value={part.partCode}
                            onChange={(e) => handlePartChange(part.id, "partCode", e.target.value)}
                            disabled={isSubmitting}
                          />
                          {partErrors[part.id]?.partCode && (
                            <p className="text-xs text-red-500 mt-1">{partErrors[part.id].partCode}</p>
                          )}
                        </label>
                      </div>

                      {/* Part Name */}
                      <div>
                        <label className="flex flex-col">
                          <div className="flex items-center gap-2 pb-2">
                            <span className="text-sm font-medium text-gray-700 dark:text-gray-300">Tên Linh Kiện</span>
                            <span className="text-red-500">*</span>
                          </div>
                          <input
                            className={`form-input w-full rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-10 px-3 text-sm ${
                              partErrors[part.id]?.partName
                                ? "border-red-500 focus:ring-red-500/50"
                                : "border-gray-300 dark:border-gray-700 focus:ring-primary/50"
                            }`}
                            placeholder="VD: Động cơ điện"
                            value={part.partName}
                            onChange={(e) => handlePartChange(part.id, "partName", e.target.value)}
                            disabled={isSubmitting}
                          />
                          {partErrors[part.id]?.partName && (
                            <p className="text-xs text-red-500 mt-1">{partErrors[part.id].partName}</p>
                          )}
                        </label>
                      </div>

                      {/* Quantity */}
                      <div>
                        <label className="flex flex-col">
                          <div className="flex items-center gap-2 pb-2">
                            <span className="text-sm font-medium text-gray-700 dark:text-gray-300">Số Lượng</span>
                            <span className="text-red-500">*</span>
                          </div>
                          <input
                            className={`form-input w-full rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-10 px-3 text-sm ${
                              partErrors[part.id]?.quantity
                                ? "border-red-500 focus:ring-red-500/50"
                                : "border-gray-300 dark:border-gray-700 focus:ring-primary/50"
                            }`}
                            type="number"
                            placeholder="0"
                            min="1"
                            value={part.quantity}
                            onChange={(e) => handlePartChange(part.id, "quantity", e.target.value)}
                            disabled={isSubmitting}
                          />
                          {partErrors[part.id]?.quantity && (
                            <p className="text-xs text-red-500 mt-1">{partErrors[part.id].quantity}</p>
                          )}
                        </label>
                      </div>

                      {/* Unit Price */}
                      <div>
                        <label className="flex flex-col">
                          <div className="flex items-center gap-2 pb-2">
                            <span className="text-sm font-medium text-gray-700 dark:text-gray-300">Đơn Giá (VNĐ)</span>
                            <span className="text-red-500">*</span>
                          </div>
                          <input
                            className={`form-input w-full rounded-lg text-gray-900 dark:text-white focus:outline-0 focus:ring-2 border bg-white dark:bg-gray-800 h-10 px-3 text-sm ${
                              partErrors[part.id]?.unitPrice
                                ? "border-red-500 focus:ring-red-500/50"
                                : "border-gray-300 dark:border-gray-700 focus:ring-primary/50"
                            }`}
                            type="number"
                            placeholder="0"
                            min="0"
                            step="1000"
                            value={part.unitPrice}
                            onChange={(e) => handlePartChange(part.id, "unitPrice", e.target.value)}
                            disabled={isSubmitting}
                          />
                          {partErrors[part.id]?.unitPrice && (
                            <p className="text-xs text-red-500 mt-1">{partErrors[part.id].unitPrice}</p>
                          )}
                        </label>
                      </div>
                    </div>

                    {/* Total Price for this part */}
                    <div className="mt-3 pt-3 border-t border-gray-200 dark:border-gray-700 flex justify-end">
                      <div className="text-sm">
                        <span className="text-gray-600 dark:text-gray-400">Thành tiền: </span>
                        <span className="font-semibold text-gray-900 dark:text-white">
                          {formatCurrency(
                            (parseInt(part.quantity) || 0) * (parseFloat(part.unitPrice) || 0)
                          )}
                        </span>
                      </div>
                    </div>
                  </div>
                ))}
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

              {/* Submit Button */}
              <div className="mt-8 pt-6 border-t border-gray-200 dark:border-gray-800 flex gap-3">
                <button
                  type="button"
                  onClick={() => router.back()}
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
                      <div className="inline-block animate-spin rounded-full h-5 w-5 border-b-2 border-white"></div>
                      <span>Đang xử lý...</span>
                    </>
                  ) : (
                    <>
                      <span className="material-symbols-outlined text-xl">send</span>
                      <span>Gửi Yêu Cầu Bảo Hành</span>
                    </>
                  )}
                </button>
              </div>
            </div>
          </div>
        </div>
      </form>
    </>
  );
}
