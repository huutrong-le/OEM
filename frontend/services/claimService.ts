/**
 * Warranty Claim Service
 * Handles all API calls related to warranty claim management
 */

import apiClient from '@/lib/apiClient';
import { WarrantyClaim, CreateClaimRequest, ClaimStatus, ClaimPart } from '@/types/claim';
import { AxiosResponse } from 'axios';

class ClaimService {
  private readonly BASE_PATH = '/claims';

  /**
   * Get all warranty claims
   * @returns Promise<WarrantyClaim[]>
   */
  async getAllClaims(): Promise<WarrantyClaim[]> {
    const response: AxiosResponse<WarrantyClaim[]> = await apiClient.get(this.BASE_PATH);
    return response.data;
  }

  /**
   * Get claim by ID
   * @param id - Claim ID
   * @returns Promise<WarrantyClaim>
   */
  async getClaimById(id: number): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.get(`${this.BASE_PATH}/${id}`);
    return response.data;
  }

  /**
   * Create a new warranty claim
   * @param claimData - Claim data to create
   * @returns Promise<WarrantyClaim>
   */
  async createClaim(claimData: CreateClaimRequest): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.post(
      this.BASE_PATH,
      claimData
    );
    return response.data;
  }

  /**
   * Update claim status
   * @param id - Claim ID
   * @param status - New status
   * @returns Promise<WarrantyClaim>
   */
  async updateClaimStatus(id: number, status: ClaimStatus): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.patch(
      `${this.BASE_PATH}/${id}/status`,
      { status }
    );
    return response.data;
  }

  /**
   * Update entire claim
   * @param id - Claim ID
   * @param claimData - Updated claim data
   * @returns Promise<WarrantyClaim>
   */
  async updateClaim(id: number, claimData: Partial<CreateClaimRequest>): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.put(
      `${this.BASE_PATH}/${id}`,
      claimData
    );
    return response.data;
  }

  /**
   * Delete a claim
   * @param id - Claim ID
   * @returns Promise<void>
   */
  async deleteClaim(id: number): Promise<void> {
    await apiClient.delete(`${this.BASE_PATH}/${id}`);
  }

  /**
   * Get claims by VIN
   * @param vin - Vehicle Identification Number
   * @returns Promise<WarrantyClaim[]>
   */
  async getClaimsByVIN(vin: string): Promise<WarrantyClaim[]> {
    const response: AxiosResponse<WarrantyClaim[]> = await apiClient.get(
      `${this.BASE_PATH}/vehicle/${vin}`
    );
    return response.data;
  }

  /**
   * Get claims by status
   * @param status - Claim status
   * @returns Promise<WarrantyClaim[]>
   */
  async getClaimsByStatus(status: ClaimStatus): Promise<WarrantyClaim[]> {
    const response: AxiosResponse<WarrantyClaim[]> = await apiClient.get(
      `${this.BASE_PATH}/status/${status}`
    );
    return response.data;
  }

  /**
   * Approve a claim
   * @param id - Claim ID
   * @param approverNote - Optional note from approver
   * @returns Promise<WarrantyClaim>
   */
  async approveClaim(id: number, approverNote?: string): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.post(
      `${this.BASE_PATH}/${id}/approve`,
      { note: approverNote }
    );
    return response.data;
  }

  /**
   * Reject a claim
   * @param id - Claim ID
   * @param rejectionReason - Reason for rejection
   * @returns Promise<WarrantyClaim>
   */
  async rejectClaim(id: number, rejectionReason: string): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.post(
      `${this.BASE_PATH}/${id}/reject`,
      { reason: rejectionReason }
    );
    return response.data;
  }

  /**
   * Mark claim as processing
   * @param id - Claim ID
   * @returns Promise<WarrantyClaim>
   */
  async startProcessing(id: number): Promise<WarrantyClaim> {
    return this.updateClaimStatus(id, ClaimStatus.PROCESSING);
  }

  /**
   * Mark claim as completed
   * @param id - Claim ID
   * @param completionNote - Optional completion note
   * @returns Promise<WarrantyClaim>
   */
  async completeClaim(id: number, completionNote?: string): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.post(
      `${this.BASE_PATH}/${id}/complete`,
      { note: completionNote }
    );
    return response.data;
  }

  /**
   * Get claim statistics
   * @returns Promise with claim statistics
   */
  async getClaimStatistics(): Promise<{
    total: number;
    pending: number;
    approved: number;
    rejected: number;
    processing: number;
    completed: number;
    totalAmount: number;
  }> {
    const response = await apiClient.get(`${this.BASE_PATH}/statistics`);
    return response.data;
  }

  /**
   * Add parts to existing claim
   * @param id - Claim ID
   * @param parts - Parts to add
   * @returns Promise<WarrantyClaim>
   */
  async addParts(id: number, parts: Omit<ClaimPart, 'id' | 'totalPrice'>[]): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.post(
      `${this.BASE_PATH}/${id}/parts`,
      { parts }
    );
    return response.data;
  }

  /**
   * Remove part from claim
   * @param claimId - Claim ID
   * @param partId - Part ID to remove
   * @returns Promise<WarrantyClaim>
   */
  async removePart(claimId: number, partId: number): Promise<WarrantyClaim> {
    const response: AxiosResponse<WarrantyClaim> = await apiClient.delete(
      `${this.BASE_PATH}/${claimId}/parts/${partId}`
    );
    return response.data;
  }

  /**
   * Search claims by multiple criteria
   * @param criteria - Search criteria
   * @returns Promise<WarrantyClaim[]>
   */
  async searchClaims(criteria: {
    vin?: string;
    status?: ClaimStatus;
    fromDate?: string;
    toDate?: string;
    minAmount?: number;
    maxAmount?: number;
  }): Promise<WarrantyClaim[]> {
    const response: AxiosResponse<WarrantyClaim[]> = await apiClient.get(
      `${this.BASE_PATH}/search`,
      {
        params: criteria,
      }
    );
    return response.data;
  }

  /**
   * Export claims to CSV/Excel
   * @param filters - Optional filters
   * @returns Promise<Blob> - File blob
   */
  async exportClaims(filters?: {
    status?: ClaimStatus;
    fromDate?: string;
    toDate?: string;
  }): Promise<Blob> {
    const response: AxiosResponse<Blob> = await apiClient.get(`${this.BASE_PATH}/export`, {
      params: filters,
      responseType: 'blob',
    });
    return response.data;
  }

  /**
   * Calculate total amount for claim parts
   * @param parts - Array of parts
   * @returns number - Total amount
   */
  calculateTotalAmount(parts: { quantity: number; unitPrice: number }[]): number {
    return parts.reduce((total, part) => {
      return total + part.quantity * part.unitPrice;
    }, 0);
  }

  /**
   * Validate claim data before submission
   * @param claimData - Claim data to validate
   * @returns Object with validation result
   */
  validateClaimData(claimData: CreateClaimRequest): {
    isValid: boolean;
    errors: string[];
  } {
    const errors: string[] = [];

    // Validate VIN
    if (!claimData.vin || claimData.vin.length !== 17) {
      errors.push('VIN must be exactly 17 characters');
    }

    // Validate mileage
    if (!claimData.mileageAtIncident || claimData.mileageAtIncident <= 0) {
      errors.push('Mileage must be greater than 0');
    }

    // Validate description
    if (!claimData.description || claimData.description.trim().length < 10) {
      errors.push('Description must be at least 10 characters');
    }

    // Validate parts
    if (!claimData.parts || claimData.parts.length === 0) {
      errors.push('At least one part is required');
    } else {
      claimData.parts.forEach((part, index) => {
        if (!part.partCode || !part.partCode.trim()) {
          errors.push(`Part ${index + 1}: Part code is required`);
        }
        if (!part.partName || !part.partName.trim()) {
          errors.push(`Part ${index + 1}: Part name is required`);
        }
        if (!part.quantity || part.quantity <= 0) {
          errors.push(`Part ${index + 1}: Quantity must be greater than 0`);
        }
        if (part.unitPrice === undefined || part.unitPrice < 0) {
          errors.push(`Part ${index + 1}: Unit price must be 0 or greater`);
        }
      });
    }

    return {
      isValid: errors.length === 0,
      errors,
    };
  }

  /**
   * Format claim status for display
   * @param status - Claim status
   * @returns Formatted status label
   */
  formatStatus(status: ClaimStatus): string {
    const statusMap: Record<ClaimStatus, string> = {
      [ClaimStatus.PENDING]: 'Chờ Duyệt',
      [ClaimStatus.APPROVED]: 'Đã Duyệt',
      [ClaimStatus.REJECTED]: 'Từ Chối',
      [ClaimStatus.PROCESSING]: 'Đang Xử Lý',
      [ClaimStatus.COMPLETED]: 'Hoàn Thành',
    };
    return statusMap[status] || status;
  }
}

// Export singleton instance
export const claimService = new ClaimService();
export default claimService;
