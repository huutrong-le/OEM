// Warranty Claim Type Definitions for OEM EV Warranty System
// ⚠️ IMPORTANT: Keep in sync with Java Backend DTOs

/**
 * Claim Part Request - Represents a damaged part in a warranty claim
 * ⚠️ MUST MATCH: Java ClaimPartRequest DTO
 * Backend fields:
 * - partCode: String
 * - partName: String
 * - quantity: Integer
 * - unitPrice: BigDecimal (use number in TS, but handle precision carefully)
 */
export interface ClaimPartRequest {
  partCode: string;
  partName: string;
  quantity: number; // Backend: Integer
  unitPrice: number; // Backend: BigDecimal - handle precision!
}

/**
 * Create Claim Request - DTO for creating a new warranty claim
 * ⚠️ MUST MATCH: Java CreateClaimRequest DTO
 * Backend fields:
 * - vin: String (17 chars)
 * - mileageAtIncident: Double (NOT Integer!)
 * - description: String
 * - parts: List<ClaimPartRequest>
 */
export interface CreateClaimRequest {
  vin: string;
  mileageAtIncident: number; // Backend: Double - allows decimals
  description: string;
  parts: ClaimPartRequest[];
}

/**
 * Warranty Claim Entity - Full claim information from backend
 */
export interface WarrantyClaim {
  id: number;
  vin: string;
  mileageAtIncident: number;
  description: string;
  status: ClaimStatus;
  totalAmount: number;
  createdAt: string;
  updatedAt: string;
  parts: ClaimPart[];
}

/**
 * Claim Part - Full part information in a claim
 */
export interface ClaimPart {
  id: number;
  partCode: string;
  partName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

/**
 * Claim Status Enum
 */
export enum ClaimStatus {
  PENDING = "PENDING",
  APPROVED = "APPROVED",
  REJECTED = "REJECTED",
  PROCESSING = "PROCESSING",
  COMPLETED = "COMPLETED",
}

/**
 * Form state for creating a claim
 */
export interface ClaimFormData {
  vin: string;
  mileageAtIncident: string;
  description: string;
}

/**
 * Part Form Data - For dynamic form array
 */
export interface PartFormData {
  id: string; // Temporary ID for React key
  partCode: string;
  partName: string;
  quantity: string;
  unitPrice: string;
}
