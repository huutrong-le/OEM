// Vehicle Type Definitions for OEM EV Warranty System
// ⚠️ IMPORTANT: Keep in sync with Java Backend DTOs

/**
 * Vehicle Entity - Represents a vehicle in the system
 * Maps to: com.example.vehicle.dto.VehicleResponse (Backend)
 */
export interface Vehicle {
  id: number;
  vin: string;
  licensePlate: string;
  ownerName: string;
  currentMileage: number; // Backend: Double
  purchaseDate: string; // ISO date string from LocalDate
  createdAt?: string;
  updatedAt?: string;
}

/**
 * Vehicle Request DTO - Used for creating/updating vehicles
 * ⚠️ MUST MATCH: Java VehicleRequest DTO exactly
 * Backend fields:
 * - vin: String (17 chars)
 * - licensePlate: String
 * - ownerName: String
 * - currentMileage: Double (NOT Integer!)
 * - purchaseDate: LocalDate (format: YYYY-MM-DD)
 */
export interface VehicleRequest {
  vin: string;
  licensePlate: string;
  ownerName: string;
  currentMileage: number; // Backend: Double - allows decimals
  purchaseDate: string; // Backend: LocalDate - ISO format YYYY-MM-DD
}

/**
 * Vehicle Form Data - Used for form state management
 */
export interface VehicleFormData {
  vin: string;
  licensePlate: string;
  ownerName: string;
  currentMileage: string; // String for form input, will be converted to number
  purchaseDate: string;
}

/**
 * API Response wrapper (optional, for consistency)
 */
export interface VehicleResponse {
  data: Vehicle[];
  message?: string;
}
