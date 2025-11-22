/**
 * API Constants and Endpoints
 * Centralized API endpoint definitions to avoid hardcoding URLs
 * 
 * ✅ Benefits:
 * - Single source of truth for all API endpoints
 * - Easy to update when backend changes
 * - Type-safe endpoint references
 * - Better maintainability
 */

// Base API URL from environment variable
export const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

/**
 * API Endpoints organized by domain
 */
export const API_ENDPOINTS = {
  // Authentication
  AUTH: {
    LOGIN: '/auth/login',
    REGISTER: '/auth/register',
    LOGOUT: '/auth/logout',
    REFRESH: '/auth/refresh',
    CHANGE_PASSWORD: '/auth/change-password',
    FORGOT_PASSWORD: '/auth/forgot-password',
    RESET_PASSWORD: '/auth/reset-password',
    VERIFY_EMAIL: '/auth/verify-email',
  },

  // User Management
  USERS: {
    BASE: '/users',
    BY_ID: (id: number) => `/users/${id}`,
    TOGGLE_STATUS: (id: number) => `/users/${id}/toggle-status`,
  },

  // Roles
  ROLES: {
    BASE: '/roles',
    PUBLIC: '/roles/public',
    BY_ID: (id: number) => `/roles/${id}`,
  },

  // Vehicle Management
  VEHICLES: {
    BASE: '/vehicles',
    BY_ID: (id: number) => `/vehicles/${id}`,
    BY_VIN: (vin: string) => `/vehicles/vin/${vin}`,
    BY_OWNER: (ownerName: string) => `/vehicles/owner/${encodeURIComponent(ownerName)}`,
    UPDATE_MILEAGE: (id: number) => `/vehicles/${id}/mileage`,
    SEARCH: '/vehicles/search',
  },

  // Warranty Claims
  CLAIMS: {
    BASE: '/claims',
    BY_ID: (id: number) => `/claims/${id}`,
    BY_VIN: (vin: string) => `/claims/vehicle/${vin}`,
    BY_STATUS: (status: string) => `/claims/status/${status}`,
    APPROVE: (id: number) => `/claims/${id}/approve`,
    REJECT: (id: number) => `/claims/${id}/reject`,
    COMPLETE: (id: number) => `/claims/${id}/complete`,
    UPDATE_STATUS: (id: number) => `/claims/${id}/status`,
    STATISTICS: '/claims/statistics',
    SEARCH: '/claims/search',
    EXPORT: '/claims/export',
    // Parts management
    ADD_PARTS: (id: number) => `/claims/${id}/parts`,
    REMOVE_PART: (claimId: number, partId: number) => `/claims/${claimId}/parts/${partId}`,
  },

  // Notifications (if needed)
  NOTIFICATIONS: {
    BASE: '/notifications',
    BY_ID: (id: number) => `/notifications/${id}`,
    MARK_READ: (id: number) => `/notifications/${id}/read`,
    MARK_ALL_READ: '/notifications/mark-all-read',
  },
} as const;

/**
 * API Request Timeout (milliseconds)
 */
export const API_TIMEOUT = 30000; // 30 seconds

/**
 * HTTP Status Codes
 */
export const HTTP_STATUS = {
  OK: 200,
  CREATED: 201,
  NO_CONTENT: 204,
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  CONFLICT: 409,
  INTERNAL_SERVER_ERROR: 500,
  SERVICE_UNAVAILABLE: 503,
} as const;

/**
 * Helper function to build query string
 */
export const buildQueryString = (params: Record<string, any>): string => {
  const searchParams = new URLSearchParams();
  
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      searchParams.append(key, String(value));
    }
  });
  
  const queryString = searchParams.toString();
  return queryString ? `?${queryString}` : '';
};

/**
 * Example usage:
 * 
 * import { API_ENDPOINTS } from '@/lib/apiConstants';
 * 
 * // Good ✅
 * await apiClient.get(API_ENDPOINTS.VEHICLES.BASE);
 * await apiClient.get(API_ENDPOINTS.VEHICLES.BY_VIN('1HGBH41JXMN109186'));
 * 
 * // Bad ❌ (Hardcoded)
 * await apiClient.get('/vehicles');
 * await apiClient.get(`/vehicles/vin/${vin}`);
 */
