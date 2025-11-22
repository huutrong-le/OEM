/**
 * Authentication Service
 * Handles all authentication-related API calls
 */

import apiClient from '@/lib/apiClient';
import { AxiosResponse } from 'axios';

// Auth Types
export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken?: string;
  user: User;
}

export interface User {
  id: number;
  username: string;
  email: string;
  roles: Role[];
  enabled: boolean;
}

export interface Role {
  id: number;
  name: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  confirmPassword?: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
  confirmNewPassword?: string;
}

class AuthService {
  private readonly BASE_PATH = '/auth';

  /**
   * Login user
   * @param credentials - Username and password
   * @returns Promise<LoginResponse>
   */
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    const response: AxiosResponse<LoginResponse> = await apiClient.post(
      `${this.BASE_PATH}/login`,
      credentials
    );

    // Store tokens in localStorage
    if (response.data.accessToken) {
      localStorage.setItem('accessToken', response.data.accessToken);
      
      if (response.data.refreshToken) {
        localStorage.setItem('refreshToken', response.data.refreshToken);
      }

      // Store user info
      if (response.data.user) {
        localStorage.setItem('user', JSON.stringify(response.data.user));
      }
    }

    return response.data;
  }

  /**
   * Register new user
   * @param userData - User registration data
   * @returns Promise<User>
   */
  async register(userData: RegisterRequest): Promise<User> {
    const response: AxiosResponse<User> = await apiClient.post(
      `${this.BASE_PATH}/register`,
      userData
    );
    return response.data;
  }

  /**
   * Logout user
   * Clears all auth data from localStorage
   */
  logout(): void {
    // Clear tokens and user data
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');

    // Redirect to login page
    if (typeof window !== 'undefined') {
      window.location.href = '/auth/login';
    }
  }

  /**
   * Get current user from localStorage
   * @returns User | null
   */
  getCurrentUser(): User | null {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      try {
        return JSON.parse(userStr);
      } catch (error) {
        console.error('Failed to parse user data:', error);
        return null;
      }
    }
    return null;
  }

  /**
   * Check if user is authenticated
   * @returns boolean
   */
  isAuthenticated(): boolean {
    const token = localStorage.getItem('accessToken');
    return !!token;
  }

  /**
   * Get access token
   * @returns string | null
   */
  getAccessToken(): string | null {
    return localStorage.getItem('accessToken');
  }

  /**
   * Get refresh token
   * @returns string | null
   */
  getRefreshToken(): string | null {
    return localStorage.getItem('refreshToken');
  }

  /**
   * Refresh access token
   * @returns Promise<string> - New access token
   */
  async refreshToken(): Promise<string> {
    const refreshToken = this.getRefreshToken();
    
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }

    const response: AxiosResponse<{ accessToken: string }> = await apiClient.post(
      `${this.BASE_PATH}/refresh`,
      { refreshToken }
    );

    // Update access token in localStorage
    localStorage.setItem('accessToken', response.data.accessToken);

    return response.data.accessToken;
  }

  /**
   * Change password
   * @param passwords - Current and new password
   * @returns Promise<void>
   */
  async changePassword(passwords: ChangePasswordRequest): Promise<void> {
    await apiClient.post(`${this.BASE_PATH}/change-password`, passwords);
  }

  /**
   * Request password reset
   * @param email - User email
   * @returns Promise<void>
   */
  async requestPasswordReset(email: string): Promise<void> {
    await apiClient.post(`${this.BASE_PATH}/forgot-password`, { email });
  }

  /**
   * Reset password with token
   * @param token - Reset token from email
   * @param newPassword - New password
   * @returns Promise<void>
   */
  async resetPassword(token: string, newPassword: string): Promise<void> {
    await apiClient.post(`${this.BASE_PATH}/reset-password`, {
      token,
      newPassword,
    });
  }

  /**
   * Verify email with token
   * @param token - Verification token
   * @returns Promise<void>
   */
  async verifyEmail(token: string): Promise<void> {
    await apiClient.post(`${this.BASE_PATH}/verify-email`, { token });
  }

  /**
   * Check if user has specific role
   * @param roleName - Role name to check
   * @returns boolean
   */
  hasRole(roleName: string): boolean {
    const user = this.getCurrentUser();
    if (!user || !user.roles) {
      return false;
    }
    return user.roles.some((role) => role.name === roleName);
  }

  /**
   * Check if user has any of the specified roles
   * @param roleNames - Array of role names
   * @returns boolean
   */
  hasAnyRole(roleNames: string[]): boolean {
    return roleNames.some((roleName) => this.hasRole(roleName));
  }

  /**
   * Check if user has all of the specified roles
   * @param roleNames - Array of role names
   * @returns boolean
   */
  hasAllRoles(roleNames: string[]): boolean {
    return roleNames.every((roleName) => this.hasRole(roleName));
  }

  /**
   * Get user's role names
   * @returns string[]
   */
  getUserRoles(): string[] {
    const user = this.getCurrentUser();
    if (!user || !user.roles) {
      return [];
    }
    return user.roles.map((role) => role.name);
  }
}

// Export singleton instance
export const authService = new AuthService();
export default authService;
