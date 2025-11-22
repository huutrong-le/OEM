/**
 * Vehicle Service
 * Handles all API calls related to vehicle management
 */

import apiClient from '@/lib/apiClient';
import { Vehicle, VehicleRequest } from '@/types/vehicle';
import { AxiosResponse } from 'axios';

class VehicleService {
  private readonly BASE_PATH = '/vehicles';

  /**
   * Get all vehicles
   * @returns Promise<Vehicle[]>
   */
  async getAllVehicles(): Promise<Vehicle[]> {
    const response: AxiosResponse<Vehicle[]> = await apiClient.get(this.BASE_PATH);
    return response.data;
  }

  /**
   * Get vehicle by ID
   * @param id - Vehicle ID
   * @returns Promise<Vehicle>
   */
  async getVehicleById(id: number): Promise<Vehicle> {
    const response: AxiosResponse<Vehicle> = await apiClient.get(`${this.BASE_PATH}/${id}`);
    return response.data;
  }

  /**
   * Get vehicle by VIN
   * @param vin - Vehicle Identification Number (17 characters)
   * @returns Promise<Vehicle>
   */
  async getVehicleByVIN(vin: string): Promise<Vehicle> {
    const response: AxiosResponse<Vehicle> = await apiClient.get(`${this.BASE_PATH}/vin/${vin}`);
    return response.data;
  }

  /**
   * Create a new vehicle
   * @param vehicleData - Vehicle data to create
   * @returns Promise<Vehicle>
   */
  async createVehicle(vehicleData: VehicleRequest): Promise<Vehicle> {
    const response: AxiosResponse<Vehicle> = await apiClient.post(this.BASE_PATH, vehicleData);
    return response.data;
  }

  /**
   * Update an existing vehicle
   * @param id - Vehicle ID
   * @param vehicleData - Updated vehicle data
   * @returns Promise<Vehicle>
   */
  async updateVehicle(id: number, vehicleData: Partial<VehicleRequest>): Promise<Vehicle> {
    const response: AxiosResponse<Vehicle> = await apiClient.put(
      `${this.BASE_PATH}/${id}`,
      vehicleData
    );
    return response.data;
  }

  /**
   * Delete a vehicle
   * @param id - Vehicle ID
   * @returns Promise<void>
   */
  async deleteVehicle(id: number): Promise<void> {
    await apiClient.delete(`${this.BASE_PATH}/${id}`);
  }

  /**
   * Update vehicle mileage
   * @param id - Vehicle ID
   * @param mileage - New mileage value
   * @returns Promise<Vehicle>
   */
  async updateMileage(id: number, mileage: number): Promise<Vehicle> {
    const response: AxiosResponse<Vehicle> = await apiClient.patch(
      `${this.BASE_PATH}/${id}/mileage`,
      { currentMileage: mileage }
    );
    return response.data;
  }

  /**
   * Search vehicles by criteria
   * @param criteria - Search criteria (owner name, license plate, etc.)
   * @returns Promise<Vehicle[]>
   */
  async searchVehicles(criteria: {
    ownerName?: string;
    licensePlate?: string;
    vinPattern?: string;
  }): Promise<Vehicle[]> {
    const response: AxiosResponse<Vehicle[]> = await apiClient.get(`${this.BASE_PATH}/search`, {
      params: criteria,
    });
    return response.data;
  }

  /**
   * Get vehicles by owner
   * @param ownerName - Owner name
   * @returns Promise<Vehicle[]>
   */
  async getVehiclesByOwner(ownerName: string): Promise<Vehicle[]> {
    const response: AxiosResponse<Vehicle[]> = await apiClient.get(
      `${this.BASE_PATH}/owner/${encodeURIComponent(ownerName)}`
    );
    return response.data;
  }

  /**
   * Check if VIN exists
   * @param vin - Vehicle Identification Number
   * @returns Promise<boolean>
   */
  async checkVINExists(vin: string): Promise<boolean> {
    try {
      await this.getVehicleByVIN(vin);
      return true;
    } catch (error) {
      return false;
    }
  }

  /**
   * Validate VIN format
   * @param vin - Vehicle Identification Number
   * @returns boolean
   */
  validateVIN(vin: string): boolean {
    // VIN must be exactly 17 characters
    if (vin.length !== 17) {
      return false;
    }

    // VIN should not contain I, O, Q (to avoid confusion with 1, 0)
    const invalidChars = /[IOQ]/i;
    if (invalidChars.test(vin)) {
      return false;
    }

    // VIN should only contain alphanumeric characters
    const validPattern = /^[A-HJ-NPR-Z0-9]{17}$/i;
    return validPattern.test(vin);
  }

  /**
   * Format VIN for display (uppercase)
   * @param vin - Vehicle Identification Number
   * @returns string
   */
  formatVIN(vin: string): string {
    return vin.toUpperCase().trim();
  }
}

// Export singleton instance
export const vehicleService = new VehicleService();
export default vehicleService;
