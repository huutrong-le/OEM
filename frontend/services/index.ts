/**
 * Services Index
 * Central export point for all API services
 */

// Export API Client
export { default as apiClient } from '@/lib/apiClient';

// Export Services
export { default as authService } from './authService';
export { default as vehicleService } from './vehicleService';
export { default as claimService } from './claimService';

// Export Types from Auth Service
export type {
  LoginRequest,
  LoginResponse,
  User,
  Role,
  RegisterRequest,
  ChangePasswordRequest,
} from './authService';

// Re-export types from type definitions
export type { Vehicle, VehicleRequest } from '@/types/vehicle';
export type {
  WarrantyClaim,
  CreateClaimRequest,
  ClaimPartRequest,
  ClaimStatus,
  ClaimPart,
} from '@/types/claim';
