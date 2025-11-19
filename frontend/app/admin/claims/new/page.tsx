'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import apiClient from '@/lib/apiClient';

interface Vehicle {
  id: number;
  vin: string;
  model: string;
  manufacturer: string;
}

interface PartInput {
  partCode: string;
  partName: string;
  quantity: number;
  unitCost: number;
}

interface FormData {
  vehicleId: string;
  vehicleVin: string;
  serviceCenterId: string;
  serviceCenterName: string;
  faultDescription: string;
  diagnosticInfo: string;
  faultCategory: string;
  estimatedCost: string;
  assignedTechnician: string;
  parts: PartInput[];
}

const faultCategories = [
  { value: 'BATTERY', label: 'Pin' },
  { value: 'MOTOR', label: 'Động cơ' },
  { value: 'ELECTRICAL', label: 'Hệ thống điện' },
  { value: 'MECHANICAL', label: 'Cơ khí' },
  { value: 'SOFTWARE', label: 'Phần mềm' },
  { value: 'OTHER', label: 'Khác' },
];

export default function NewClaimPage() {
  const router = useRouter();
  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [formData, setFormData] = useState<FormData>({
    vehicleId: '',
    vehicleVin: '',
    serviceCenterId: '',
    serviceCenterName: '',
    faultDescription: '',
    diagnosticInfo: '',
    faultCategory: 'BATTERY',
    estimatedCost: '',
    assignedTechnician: '',
    parts: [],
  });

  useEffect(() => {
    fetchVehicles();
  }, []);

  const fetchVehicles = async () => {
    try {
      const response = await apiClient.get('/api/vehicles');
      setVehicles(response.data.content || response.data);
    } catch (err) {
      console.error('Error fetching vehicles:', err);
    }
  };

  const handleVehicleChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const vehicleId = e.target.value;
    const selectedVehicle = vehicles.find((v) => v.id.toString() === vehicleId);
    
    setFormData({
      ...formData,
      vehicleId,
      vehicleVin: selectedVehicle?.vin || '',
    });
  };

  const handleInputChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) => {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value,
    });
  };

  const handleAddPart = () => {
    setFormData({
      ...formData,
      parts: [
        ...formData.parts,
        { partCode: '', partName: '', quantity: 1, unitCost: 0 },
      ],
    });
  };

  const handleRemovePart = (index: number) => {
    const newParts = formData.parts.filter((_, i) => i !== index);
    setFormData({ ...formData, parts: newParts });
  };

  const handlePartChange = (
    index: number,
    field: keyof PartInput,
    value: string | number
  ) => {
    const newParts = [...formData.parts];
    newParts[index] = { ...newParts[index], [field]: value };
    setFormData({ ...formData, parts: newParts });
  };

  const validateForm = (): boolean => {
    if (!formData.vehicleId) {
      setError('Vui lòng chọn phương tiện');
      return false;
    }
    if (!formData.serviceCenterId) {
      setError('Vui lòng nhập ID trung tâm dịch vụ');
      return false;
    }
    if (!formData.serviceCenterName.trim()) {
      setError('Vui lòng nhập tên trung tâm dịch vụ');
      return false;
    }
    if (!formData.faultDescription.trim()) {
      setError('Vui lòng nhập mô tả lỗi');
      return false;
    }
    if (!formData.diagnosticInfo.trim()) {
      setError('Vui lòng nhập thông tin chẩn đoán');
      return false;
    }
    if (!formData.estimatedCost || parseFloat(formData.estimatedCost) <= 0) {
      setError('Vui lòng nhập chi phí ước tính hợp lệ');
      return false;
    }
    return true;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!validateForm()) {
      return;
    }

    setLoading(true);
    try {
      const payload = {
        vehicleId: parseInt(formData.vehicleId),
        vehicleVin: formData.vehicleVin,
        serviceCenterId: parseInt(formData.serviceCenterId),
        serviceCenterName: formData.serviceCenterName,
        faultDescription: formData.faultDescription,
        diagnosticInfo: formData.diagnosticInfo,
        faultCategory: formData.faultCategory,
        estimatedCost: parseFloat(formData.estimatedCost),
        assignedTechnician: formData.assignedTechnician || null,
        parts: formData.parts.map((part) => ({
          partCode: part.partCode,
          partName: part.partName,
          quantity: parseInt(part.quantity.toString()),
          unitCost: parseFloat(part.unitCost.toString()),
        })),
      };

      const response = await apiClient.post('/api/warranty-claims', payload);
      
      // Navigate to the created claim details page
      router.push(`/admin/claims/${response.data.id}`);
    } catch (err: any) {
      setError(
        err.response?.data?.message ||
        'Không thể tạo yêu cầu bảo hành. Vui lòng thử lại.'
      );
      console.error('Error creating claim:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-6 max-w-4xl mx-auto">
      {/* Header */}
      <div className="mb-6">
        <h1 className="text-3xl font-bold text-gray-900">Tạo Yêu cầu Bảo hành Mới</h1>
        <p className="text-gray-600 mt-2">Điền thông tin để tạo yêu cầu bảo hành</p>
      </div>

      {error && (
        <div className="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
          <strong className="font-bold">Lỗi!</strong>
          <span className="block sm:inline"> {error}</span>
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* Vehicle Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Thông tin Phương tiện</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Phương tiện <span className="text-red-500">*</span>
              </label>
              <select
                name="vehicleId"
                value={formData.vehicleId}
                onChange={handleVehicleChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              >
                <option value="">Chọn phương tiện</option>
                {vehicles.map((vehicle) => (
                  <option key={vehicle.id} value={vehicle.id}>
                    {vehicle.vin} - {vehicle.manufacturer} {vehicle.model}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">VIN</label>
              <input
                type="text"
                name="vehicleVin"
                value={formData.vehicleVin}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-50"
                readOnly
              />
            </div>
          </div>
        </div>

        {/* Service Center Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Thông tin Trung tâm Dịch vụ</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                ID Trung tâm <span className="text-red-500">*</span>
              </label>
              <input
                type="number"
                name="serviceCenterId"
                value={formData.serviceCenterId}
                onChange={handleInputChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Tên Trung tâm <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                name="serviceCenterName"
                value={formData.serviceCenterName}
                onChange={handleInputChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>
          </div>
        </div>

        {/* Fault Information */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Thông tin Lỗi</h2>
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Danh mục Lỗi <span className="text-red-500">*</span>
              </label>
              <select
                name="faultCategory"
                value={formData.faultCategory}
                onChange={handleInputChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              >
                {faultCategories.map((category) => (
                  <option key={category.value} value={category.value}>
                    {category.label}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Mô tả Lỗi <span className="text-red-500">*</span>
              </label>
              <textarea
                name="faultDescription"
                value={formData.faultDescription}
                onChange={handleInputChange}
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Thông tin Chẩn đoán <span className="text-red-500">*</span>
              </label>
              <textarea
                name="diagnosticInfo"
                value={formData.diagnosticInfo}
                onChange={handleInputChange}
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>
          </div>
        </div>

        {/* Cost and Technician */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Chi phí & Kỹ thuật viên</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Chi phí Ước tính (VND) <span className="text-red-500">*</span>
              </label>
              <input
                type="number"
                name="estimatedCost"
                value={formData.estimatedCost}
                onChange={handleInputChange}
                min="0"
                step="1000"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Kỹ thuật viên
              </label>
              <input
                type="text"
                name="assignedTechnician"
                value={formData.assignedTechnician}
                onChange={handleInputChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
          </div>
        </div>

        {/* Parts */}
        <div className="bg-white rounded-lg shadow p-6">
          <div className="flex justify-between items-center mb-4">
            <h2 className="text-xl font-semibold text-gray-900">Linh kiện Thay thế</h2>
            <button
              type="button"
              onClick={handleAddPart}
              className="bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition-colors"
            >
              + Thêm Linh kiện
            </button>
          </div>

          {formData.parts.length === 0 ? (
            <p className="text-gray-500 text-center py-4">Chưa có linh kiện nào</p>
          ) : (
            <div className="space-y-4">
              {formData.parts.map((part, index) => (
                <div key={index} className="border border-gray-200 rounded-lg p-4">
                  <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">
                        Mã Linh kiện
                      </label>
                      <input
                        type="text"
                        value={part.partCode}
                        onChange={(e) => handlePartChange(index, 'partCode', e.target.value)}
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                      />
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">
                        Tên Linh kiện
                      </label>
                      <input
                        type="text"
                        value={part.partName}
                        onChange={(e) => handlePartChange(index, 'partName', e.target.value)}
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                      />
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">
                        Số lượng
                      </label>
                      <input
                        type="number"
                        value={part.quantity}
                        onChange={(e) => handlePartChange(index, 'quantity', parseInt(e.target.value))}
                        min="1"
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                      />
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">
                        Đơn giá
                      </label>
                      <input
                        type="number"
                        value={part.unitCost}
                        onChange={(e) => handlePartChange(index, 'unitCost', parseFloat(e.target.value))}
                        min="0"
                        step="1000"
                        className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                      />
                    </div>
                  </div>

                  <div className="mt-4 flex justify-end">
                    <button
                      type="button"
                      onClick={() => handleRemovePart(index)}
                      className="text-red-600 hover:text-red-800 font-medium"
                    >
                      Xóa
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Submit Buttons */}
        <div className="flex justify-end gap-4">
          <button
            type="button"
            onClick={() => router.push('/admin/claims')}
            className="px-6 py-3 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition-colors font-medium"
            disabled={loading}
          >
            Hủy
          </button>
          <button
            type="submit"
            disabled={loading}
            className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors font-medium disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? 'Đang xử lý...' : 'Tạo Yêu cầu'}
          </button>
        </div>
      </form>
    </div>
  );
}
