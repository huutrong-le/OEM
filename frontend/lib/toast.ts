/**
 * Toast Notification Utility
 * Simple, professional toast notifications without external dependencies
 * 
 * Features:
 * - Success, Error, Warning, Info types
 * - Auto-dismiss after duration
 * - Stacking multiple toasts
 * - Smooth animations
 * - Dark mode support
 */

export type ToastType = 'success' | 'error' | 'warning' | 'info';

export interface ToastOptions {
  message: string;
  type?: ToastType;
  duration?: number; // milliseconds
  position?: 'top-right' | 'top-left' | 'bottom-right' | 'bottom-left' | 'top-center';
}

class ToastManager {
  private container: HTMLDivElement | null = null;
  private toasts: Map<string, HTMLDivElement> = new Map();

  /**
   * Initialize toast container
   */
  private initContainer(position: ToastOptions['position'] = 'top-right') {
    if (this.container) return;

    this.container = document.createElement('div');
    this.container.id = 'toast-container';
    this.container.className = `toast-container toast-${position}`;
    
    // Styles
    const style = document.createElement('style');
    style.textContent = `
      .toast-container {
        position: fixed;
        z-index: 9999;
        display: flex;
        flex-direction: column;
        gap: 12px;
        padding: 16px;
        pointer-events: none;
      }
      
      .toast-top-right {
        top: 0;
        right: 0;
      }
      
      .toast-top-left {
        top: 0;
        left: 0;
      }
      
      .toast-bottom-right {
        bottom: 0;
        right: 0;
      }
      
      .toast-bottom-left {
        bottom: 0;
        left: 0;
      }
      
      .toast-top-center {
        top: 0;
        left: 50%;
        transform: translateX(-50%);
      }
      
      .toast {
        pointer-events: auto;
        min-width: 300px;
        max-width: 500px;
        padding: 16px 20px;
        border-radius: 12px;
        box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1), 0 4px 6px rgba(0, 0, 0, 0.05);
        display: flex;
        align-items: center;
        gap: 12px;
        animation: slideIn 0.3s ease-out;
        transition: all 0.3s ease;
        backdrop-filter: blur(10px);
        border: 1px solid rgba(255, 255, 255, 0.1);
      }
      
      .toast.removing {
        animation: slideOut 0.3s ease-in forwards;
      }
      
      @keyframes slideIn {
        from {
          transform: translateX(100%);
          opacity: 0;
        }
        to {
          transform: translateX(0);
          opacity: 1;
        }
      }
      
      @keyframes slideOut {
        from {
          transform: translateX(0);
          opacity: 1;
        }
        to {
          transform: translateX(100%);
          opacity: 0;
        }
      }
      
      .toast-success {
        background: linear-gradient(135deg, #10b981 0%, #059669 100%);
        color: white;
      }
      
      .toast-error {
        background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
        color: white;
      }
      
      .toast-warning {
        background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
        color: white;
      }
      
      .toast-info {
        background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
        color: white;
      }
      
      .toast-icon {
        flex-shrink: 0;
        width: 24px;
        height: 24px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
      }
      
      .toast-message {
        flex: 1;
        font-size: 14px;
        font-weight: 500;
        line-height: 1.5;
      }
      
      .toast-close {
        flex-shrink: 0;
        width: 24px;
        height: 24px;
        border: none;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 6px;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        font-size: 18px;
        transition: background 0.2s;
      }
      
      .toast-close:hover {
        background: rgba(255, 255, 255, 0.3);
      }
      
      /* Dark mode adjustments */
      @media (prefers-color-scheme: dark) {
        .toast {
          box-shadow: 0 10px 25px rgba(0, 0, 0, 0.3), 0 4px 6px rgba(0, 0, 0, 0.1);
        }
      }
    `;
    
    document.head.appendChild(style);
    document.body.appendChild(this.container);
  }

  /**
   * Show a toast notification
   */
  show(options: ToastOptions): string {
    const {
      message,
      type = 'info',
      duration = 5000,
      position = 'top-right'
    } = options;

    this.initContainer(position);

    const id = `toast-${Date.now()}-${Math.random()}`;
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.setAttribute('role', 'alert');
    toast.setAttribute('aria-live', 'polite');

    // Icon based on type
    const icons = {
      success: '✓',
      error: '✕',
      warning: '⚠',
      info: 'ℹ'
    };

    toast.innerHTML = `
      <span class="toast-icon">${icons[type]}</span>
      <span class="toast-message">${message}</span>
      <button class="toast-close" aria-label="Close">&times;</button>
    `;

    // Close button handler
    const closeButton = toast.querySelector('.toast-close');
    closeButton?.addEventListener('click', () => this.dismiss(id));

    this.container?.appendChild(toast);
    this.toasts.set(id, toast);

    // Auto-dismiss
    if (duration > 0) {
      setTimeout(() => this.dismiss(id), duration);
    }

    return id;
  }

  /**
   * Dismiss a specific toast
   */
  dismiss(id: string): void {
    const toast = this.toasts.get(id);
    if (!toast) return;

    toast.classList.add('removing');
    
    setTimeout(() => {
      toast.remove();
      this.toasts.delete(id);
      
      // Remove container if no toasts left
      if (this.toasts.size === 0 && this.container) {
        this.container.remove();
        this.container = null;
      }
    }, 300);
  }

  /**
   * Dismiss all toasts
   */
  dismissAll(): void {
    this.toasts.forEach((_, id) => this.dismiss(id));
  }

  // Convenience methods
  success(message: string, duration?: number): string {
    return this.show({ message, type: 'success', duration });
  }

  error(message: string, duration?: number): string {
    return this.show({ message, type: 'error', duration });
  }

  warning(message: string, duration?: number): string {
    return this.show({ message, type: 'warning', duration });
  }

  info(message: string, duration?: number): string {
    return this.show({ message, type: 'info', duration });
  }
}

// Export singleton instance
export const toast = new ToastManager();

/**
 * Usage Examples:
 * 
 * import { toast } from '@/lib/toast';
 * 
 * // Success notification
 * toast.success('Vehicle created successfully!');
 * 
 * // Error notification
 * toast.error('Failed to create vehicle. Please try again.');
 * 
 * // Warning
 * toast.warning('VIN already exists in the system.');
 * 
 * // Info
 * toast.info('Loading vehicle data...');
 * 
 * // Custom duration (10 seconds)
 * toast.success('Saved!', 10000);
 * 
 * // Dismiss specific toast
 * const id = toast.info('Processing...');
 * setTimeout(() => toast.dismiss(id), 2000);
 * 
 * // Dismiss all toasts
 * toast.dismissAll();
 */
