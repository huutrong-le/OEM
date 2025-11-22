import axios, { AxiosError, AxiosResponse, InternalAxiosRequestConfig } from 'axios';

/**
 * API Client Configuration for OEM EV Warranty System
 * 
 * Features:
 * - Automatic token injection from localStorage
 * - 401 Unauthorized handling with auto-logout
 * - Request/Response logging in development
 * - Standardized error handling
 */

// === (1) Create Axios Instance ===
const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000, // 30 seconds timeout
});

// === (2) Request Interceptor ===
// Automatically attach JWT token to every request
apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // Get token from localStorage
    const token = localStorage.getItem('accessToken');
    
    if (token && config.headers) {
      // Attach Bearer token to Authorization header
      config.headers.Authorization = `Bearer ${token}`;
    }

    // Log request in development
    if (process.env.NODE_ENV === 'development') {
      console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`, {
        headers: config.headers,
        data: config.data,
      });
    }

    return config;
  },
  (error: AxiosError) => {
    console.error('[API Request Error]', error);
    return Promise.reject(error);
  }
);

// === (3) Response Interceptor ===
// Handle common response scenarios
apiClient.interceptors.response.use(
  (response: AxiosResponse) => {
    // Log successful response in development
    if (process.env.NODE_ENV === 'development') {
      console.log(`[API Response] ${response.config.method?.toUpperCase()} ${response.config.url}`, {
        status: response.status,
        data: response.data,
      });
    }

    return response;
  },
  (error: AxiosError) => {
    // Log error response in development
    if (process.env.NODE_ENV === 'development') {
      console.error('[API Error]', {
        url: error.config?.url,
        method: error.config?.method,
        status: error.response?.status,
        data: error.response?.data,
      });
    }

    // Handle specific error codes
    if (error.response) {
      switch (error.response.status) {
        case 401:
          // Unauthorized - Token expired or invalid
          handleUnauthorized();
          break;
        
        case 403:
          // Forbidden - User doesn't have permission
          console.error('Access Denied: You do not have permission to access this resource.');
          break;
        
        case 404:
          // Not Found
          console.error('Resource not found:', error.config?.url);
          break;
        
        case 500:
          // Internal Server Error
          console.error('Server error. Please try again later.');
          break;
        
        case 503:
          // Service Unavailable
          console.error('Service temporarily unavailable. Please try again later.');
          break;
        
        default:
          console.error('An error occurred:', error.message);
      }
    } else if (error.request) {
      // Request was made but no response received (network error)
      console.error('Network error: Unable to connect to the server. Please check your internet connection.');
    } else {
      // Something else happened
      console.error('Error:', error.message);
    }

    return Promise.reject(error);
  }
);

// === (4) Unauthorized Handler ===
// Logout user when token is invalid or expired
const handleUnauthorized = () => {
  console.warn('Session expired or unauthorized. Logging out...');
  
  // Clear all auth data from localStorage
  localStorage.removeItem('accessToken');
  localStorage.removeItem('refreshToken');
  localStorage.removeItem('user');
  
  // Show notification to user (optional)
  if (typeof window !== 'undefined') {
    // You can use a toast library here if available
    alert('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.');
  }
  
  // Redirect to login page
  window.location.href = '/auth/login';
};

// === (5) Export API Client ===
export default apiClient;

// === (6) Export Helper Types ===
export type { AxiosError, AxiosResponse };