'use client';

import { useState, useEffect } from 'react';
import { useRouter, useParams } from 'next/navigation';
import apiClient from '@/lib/apiClient';

interface Part {
  id: number;
  partCode: string;
  partName: string;
  quantity: number;
  unitCost: number;
}

interface Attachment {
  id: number;
  fileName: string;
  fileUrl: string;
  fileType: string;
  uploadedDate: string;
}

interface HistoryEntry {
  id: number;
  action: string;
  performedBy: string;
  performedAt: string;
  notes?: string;
}

interface ClaimDetails {
  id: number;
  claimNumber: string;
  vehicleId: number;
  vehicleVin: string;
  vehicleModel: string;
  vehicleManufacturer: string;
  serviceCenterId: number;
  serviceCenterName: string;
  status: string;
  faultCategory: string;
  faultDescription: string;
  diagnosticInfo: string;
  estimatedCost: number;
  approvedCost?: number;
  actualCost?: number;
  assignedTechnician?: string;
  submittedDate?: string;
  approvedDate?: string;
  rejectedDate?: string;
  completedDate?: string;
  rejectionReason?: string;
  reviewerNotes?: string;
  createdAt: string;
  parts: Part[];
  attachments: Attachment[];
  history: HistoryEntry[];
}

const statusColors: { [key: string]: string } = {
  DRAFT: 'bg-gray-100 text-gray-800',
  SUBMITTED: 'bg-blue-100 text-blue-800',
  UNDER_REVIEW: 'bg-yellow-100 text-yellow-800',
  APPROVED: 'bg-green-100 text-green-800',
  REJECTED: 'bg-red-100 text-red-800',
  IN_PROGRESS: 'bg-indigo-100 text-indigo-800',
  COMPLETED: 'bg-purple-100 text-purple-800',
  CANCELLED: 'bg-gray-100 text-gray-800',
};

const statusLabels: { [key: string]: string } = {
  DRAFT: 'Nháp',
  SUBMITTED: 'Đã gửi',
  UNDER_REVIEW: 'Đang xem xét',
  APPROVED: 'Đã duyệt',
  REJECTED: 'Từ chối',
  IN_PROGRESS: 'Đang xử lý',
  COMPLETED: 'Hoàn thành',
  CANCELLED: 'Đã hủy',
};

const categoryLabels: { [key: string]: string } = {
  BATTERY: 'Pin',
  MOTOR: 'Động cơ',
  ELECTRICAL: 'Hệ thống điện',
  MECHANICAL: 'Cơ khí',
  SOFTWARE: 'Phần mềm',
  OTHER: 'Khác',
};

export default function ClaimDetailsPage() {
  const router = useRouter();
  const params = useParams();
  const claimId = params?.id as string;

  const [claim, setClaim] = useState<ClaimDetails | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actionLoading, setActionLoading] = useState(false);

  useEffect(() => {
    if (claimId) {
      fetchClaimDetails();
    }
  }, [claimId]);

  const fetchClaimDetails = async () => {
    try {
      setLoading(true);
      setError(null);
      const response = await apiClient.get(`/api/warranty-claims/${claimId}/details`);
      setClaim(response.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Không thể tải thông tin yêu cầu bảo hành');
      console.error('Error fetching claim details:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleAction = async (action: string, additionalData?: any) => {
    if (!claim) return;

    setActionLoading(true);
    try {
      let endpoint = '';
      let payload = additionalData || {};

      switch (action) {
        case 'submit':
          endpoint = `/api/warranty-claims/${claimId}/submit`;
          break;
        case 'approve':
          const approvedCost = prompt('Nhập chi phí phê duyệt (VND):');
          if (!approvedCost) return;
          endpoint = `/api/warranty-claims/${claimId}/approve`;
          payload = { approvedCost: parseFloat(approvedCost) };
          break;
        case 'reject':
          const rejectionReason = prompt('Nhập lý do từ chối:');
          if (!rejectionReason) return;
          endpoint = `/api/warranty-claims/${claimId}/reject`;
          payload = { rejectionReason };
          break;
        case 'start-progress':
          endpoint = `/api/warranty-claims/${claimId}/start-progress`;
          break;
        case 'complete':
          const actualCost = prompt('Nhập chi phí thực tế (VND):');
          if (!actualCost) return;
          endpoint = `/api/warranty-claims/${claimId}/complete`;
          payload = { actualCost: parseFloat(actualCost) };
          break;
        case 'cancel':
          if (!confirm('Bạn có chắc chắn muốn hủy yêu cầu này?')) return;
          endpoint = `/api/warranty-claims/${claimId}/cancel`;
          break;
        default:
          return;
      }

      await apiClient.post(endpoint, payload);
      await fetchClaimDetails(); // Refresh data
    } catch (err: any) {
      alert(err.response?.data?.message || 'Không thể thực hiện hành động này');
      console.error('Error performing action:', err);
    } finally {
      setActionLoading(false);
    }
  };

  const formatCurrency = (amount: number) => {
    if (!amount) return 'N/A';
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
    }).format(amount);
  };

  const formatDate = (dateString: string) => {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleDateString('vi-VN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const renderActionButtons = () => {
    if (!claim) return null;

    const buttons = [];

    switch (claim.status) {
      case 'DRAFT':
        buttons.push(
          <button
            key="submit"
            onClick={() => handleAction('submit')}
            className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700"
          >
            Gửi yêu cầu
          </button>
        );
        break;

      case 'SUBMITTED':
      case 'UNDER_REVIEW':
        buttons.push(
          <button
            key="approve"
            onClick={() => handleAction('approve')}
            className="bg-green-600 text-white px-6 py-2 rounded-lg hover:bg-green-700"
          >
            Phê duyệt
          </button>,
          <button
            key="reject"
            onClick={() => handleAction('reject')}
            className="bg-red-600 text-white px-6 py-2 rounded-lg hover:bg-red-700"
          >
            Từ chối
          </button>
        );
        break;

      case 'APPROVED':
        buttons.push(
          <button
            key="start"
            onClick={() => handleAction('start-progress')}
            className="bg-indigo-600 text-white px-6 py-2 rounded-lg hover:bg-indigo-700"
          >
            Bắt đầu Xử lý
          </button>
        );
        break;

      case 'IN_PROGRESS':
        buttons.push(
          <button
            key="complete"
            onClick={() => handleAction('complete')}
            className="bg-purple-600 text-white px-6 py-2 rounded-lg hover:bg-purple-700"
          >
            Hoàn thành
          </button>
        );
        break;
    }

    if (['DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'APPROVED'].includes(claim.status)) {
      buttons.push(
        <button
          key="cancel"
          onClick={() => handleAction('cancel')}
          className="bg-gray-600 text-white px-6 py-2 rounded-lg hover:bg-gray-700"
        >
          Hủy
        </button>
      );
    }

    return buttons;
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (error || !claim) {
    return (
      <div className="p-6">
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
          <strong className="font-bold">Lỗi!</strong>
          <span className="block sm:inline"> {error || 'Không tìm thấy yêu cầu bảo hành'}</span>
          <button
            onClick={() => router.push('/admin/claims')}
            className="mt-2 bg-red-600 text-white px-4 py-2 rounded hover:bg-red-700"
          >
            Quay lại Danh sách
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="mb-6 flex justify-between items-start">
        <div>
          <button
            onClick={() => router.push('/admin/claims')}
            className="text-blue-600 hover:text-blue-800 mb-2"
          >
            ← Quay lại Danh sách
          </button>
          <h1 className="text-3xl font-bold text-gray-900">Chi tiết Yêu cầu Bảo hành</h1>
          <p className="text-gray-600 mt-2">Số claim: {claim.claimNumber}</p>
        </div>
        <span
          className={`px-4 py-2 text-sm font-semibold rounded-full ${
            statusColors[claim.status] || 'bg-gray-100 text-gray-800'
          }`}
        >
          {statusLabels[claim.status] || claim.status}
        </span>
      </div>

      {/* Action Buttons */}
      {(() => {
        const actionButtons = renderActionButtons();
        if (!actionButtons || actionButtons.length === 0) return null;
        return (
          <div className="mb-6 flex gap-3">
            {actionButtons}
          </div>
        );
      })()}

      {/* Basic Information */}
      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Thông tin Cơ bản</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <span className="text-sm font-medium text-gray-500">Phương tiện:</span>
            <p className="text-gray-900">
              {claim.vehicleManufacturer} {claim.vehicleModel}
            </p>
          </div>
          <div>
            <span className="text-sm font-medium text-gray-500">VIN:</span>
            <p className="text-gray-900">{claim.vehicleVin}</p>
          </div>
          <div>
            <span className="text-sm font-medium text-gray-500">Trung tâm Dịch vụ:</span>
            <p className="text-gray-900">{claim.serviceCenterName}</p>
          </div>
          <div>
            <span className="text-sm font-medium text-gray-500">Kỹ thuật viên:</span>
            <p className="text-gray-900">{claim.assignedTechnician || 'Chưa phân công'}</p>
          </div>
          <div>
            <span className="text-sm font-medium text-gray-500">Danh mục Lỗi:</span>
            <p className="text-gray-900">{categoryLabels[claim.faultCategory] || claim.faultCategory}</p>
          </div>
          <div>
            <span className="text-sm font-medium text-gray-500">Ngày tạo:</span>
            <p className="text-gray-900">{formatDate(claim.createdAt)}</p>
          </div>
        </div>
      </div>

      {/* Fault Description */}
      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Mô tả Lỗi</h2>
        <div className="space-y-4">
          <div>
            <span className="text-sm font-medium text-gray-500">Mô tả:</span>
            <p className="text-gray-900 mt-1 whitespace-pre-wrap">{claim.faultDescription}</p>
          </div>
          <div>
            <span className="text-sm font-medium text-gray-500">Thông tin Chẩn đoán:</span>
            <p className="text-gray-900 mt-1 whitespace-pre-wrap">{claim.diagnosticInfo}</p>
          </div>
        </div>
      </div>

      {/* Cost Information */}
      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Thông tin Chi phí</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <span className="text-sm font-medium text-gray-500">Chi phí Ước tính:</span>
            <p className="text-lg font-semibold text-gray-900">{formatCurrency(claim.estimatedCost)}</p>
          </div>
          {claim.approvedCost && (
            <div>
              <span className="text-sm font-medium text-gray-500">Chi phí Phê duyệt:</span>
              <p className="text-lg font-semibold text-green-600">{formatCurrency(claim.approvedCost)}</p>
            </div>
          )}
          {claim.actualCost && (
            <div>
              <span className="text-sm font-medium text-gray-500">Chi phí Thực tế:</span>
              <p className="text-lg font-semibold text-purple-600">{formatCurrency(claim.actualCost)}</p>
            </div>
          )}
        </div>
      </div>

      {/* Parts List */}
      {claim.parts && claim.parts.length > 0 && (
        <div className="bg-white rounded-lg shadow p-6 mb-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Linh kiện Thay thế</h2>
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Mã</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Tên</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Số lượng</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Đơn giá</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Thành tiền</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {claim.parts.map((part) => (
                  <tr key={part.id}>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{part.partCode}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{part.partName}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{part.quantity}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{formatCurrency(part.unitCost)}</td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                      {formatCurrency(part.quantity * part.unitCost)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Review Notes */}
      {(claim.reviewerNotes || claim.rejectionReason) && (
        <div className="bg-white rounded-lg shadow p-6 mb-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Ghi chú Đánh giá</h2>
          {claim.reviewerNotes && (
            <div className="mb-3">
              <span className="text-sm font-medium text-gray-500">Ghi chú:</span>
              <p className="text-gray-900 mt-1">{claim.reviewerNotes}</p>
            </div>
          )}
          {claim.rejectionReason && (
            <div className="bg-red-50 border border-red-200 rounded p-3">
              <span className="text-sm font-medium text-red-700">Lý do Từ chối:</span>
              <p className="text-red-900 mt-1">{claim.rejectionReason}</p>
            </div>
          )}
        </div>
      )}

      {/* History Timeline */}
      {claim.history && claim.history.length > 0 && (
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Lịch sử Thay đổi</h2>
          <div className="space-y-4">
            {claim.history.map((entry, index) => (
              <div key={entry.id} className="flex">
                <div className="flex flex-col items-center mr-4">
                  <div className="w-3 h-3 bg-blue-600 rounded-full"></div>
                  {index < claim.history.length - 1 && <div className="w-0.5 h-full bg-gray-300 mt-1"></div>}
                </div>
                <div className="flex-1 pb-4">
                  <div className="flex justify-between items-start">
                    <div>
                      <p className="font-medium text-gray-900">{entry.action}</p>
                      <p className="text-sm text-gray-600">Bởi: {entry.performedBy}</p>
                      {entry.notes && <p className="text-sm text-gray-700 mt-1">{entry.notes}</p>}
                    </div>
                    <span className="text-sm text-gray-500">{formatDate(entry.performedAt)}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
