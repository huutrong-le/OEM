/**
 * Form Validation Utilities
 * Centralized validation rules for consistent form validation
 * 
 * Benefits:
 * - Reusable validation logic
 * - Consistent error messages
 * - Easy to test and maintain
 * - Type-safe validation
 */

/**
 * Validation result type
 */
export interface ValidationResult {
  isValid: boolean;
  error?: string;
}

/**
 * Vehicle VIN Validation
 * VIN must be exactly 17 characters, alphanumeric, no I, O, Q
 */
export const validateVIN = (vin: string): ValidationResult => {
  if (!vin || !vin.trim()) {
    return { isValid: false, error: 'VIN không được để trống' };
  }

  const trimmedVIN = vin.trim();

  if (trimmedVIN.length !== 17) {
    return { isValid: false, error: 'VIN phải có đúng 17 ký tự' };
  }

  // VIN should not contain I, O, Q (to avoid confusion with 1, 0)
  if (/[IOQ]/i.test(trimmedVIN)) {
    return { isValid: false, error: 'VIN không được chứa I, O, hoặc Q' };
  }

  // VIN should only contain alphanumeric characters
  if (!/^[A-HJ-NPR-Z0-9]{17}$/i.test(trimmedVIN)) {
    return { isValid: false, error: 'VIN chỉ được chứa chữ cái và số (A-Z, 0-9)' };
  }

  return { isValid: true };
};

/**
 * Vietnamese License Plate Validation
 * Format: XX(X)-XXXXX or XXXX-XXXXX
 * Example: 30A-12345, 51B-123.45, 29C1-12345
 */
export const validateLicensePlate = (plate: string): ValidationResult => {
  if (!plate || !plate.trim()) {
    return { isValid: false, error: 'Biển số xe không được để trống' };
  }

  const trimmedPlate = plate.trim();

  // Vietnamese license plate patterns
  const patterns = [
    /^\d{2}[A-Z]-\d{4,5}(\.\d{2})?$/i,           // 30A-12345, 51B-123.45
    /^\d{2}[A-Z]\d-\d{4,5}(\.\d{2})?$/i,         // 29C1-12345
    /^\d{2}[A-Z]{2}-\d{4,5}(\.\d{2})?$/i,        // 30AB-12345
    /^\d{2}-[A-Z]\d{4,5}(\.\d{2})?$/i,           // 80-E12345
  ];

  const isValid = patterns.some(pattern => pattern.test(trimmedPlate));

  if (!isValid) {
    return {
      isValid: false,
      error: 'Biển số xe không đúng định dạng (VD: 30A-12345, 51B-123.45)'
    };
  }

  return { isValid: true };
};

/**
 * Mileage (ODO) Validation
 * Must be a positive number (can be decimal for accuracy)
 */
export const validateMileage = (
  mileage: string | number,
  options?: {
    required?: boolean;
    min?: number;
    max?: number;
    allowZero?: boolean;
  }
): ValidationResult => {
  const { required = true, min, max, allowZero = false } = options || {};

  // Check if empty
  if (!mileage && mileage !== 0) {
    if (required) {
      return { isValid: false, error: 'ODO không được để trống' };
    }
    return { isValid: true };
  }

  // Convert to number
  const mileageNum = typeof mileage === 'string' ? parseFloat(mileage) : mileage;

  // Check if valid number
  if (isNaN(mileageNum)) {
    return { isValid: false, error: 'ODO phải là số hợp lệ' };
  }

  // Check if negative
  if (mileageNum < 0) {
    return { isValid: false, error: 'ODO không được âm' };
  }

  // Check if zero (when not allowed)
  if (!allowZero && mileageNum === 0) {
    return { isValid: false, error: 'ODO phải lớn hơn 0' };
  }

  // Check minimum value
  if (min !== undefined && mileageNum < min) {
    return { isValid: false, error: `ODO phải lớn hơn hoặc bằng ${min.toLocaleString('vi-VN')} km` };
  }

  // Check maximum value
  if (max !== undefined && mileageNum > max) {
    return { isValid: false, error: `ODO không được vượt quá ${max.toLocaleString('vi-VN')} km` };
  }

  return { isValid: true };
};

/**
 * Date Validation
 * Check if date is valid and optionally within range
 */
export const validateDate = (
  date: string,
  options?: {
    required?: boolean;
    allowFuture?: boolean;
    allowPast?: boolean;
    minDate?: Date | string;
    maxDate?: Date | string;
  }
): ValidationResult => {
  const { required = true, allowFuture = false, allowPast = true, minDate, maxDate } = options || {};

  // Check if empty
  if (!date || !date.trim()) {
    if (required) {
      return { isValid: false, error: 'Ngày không được để trống' };
    }
    return { isValid: true };
  }

  // Parse date
  const dateObj = new Date(date);
  
  // Check if valid date
  if (isNaN(dateObj.getTime())) {
    return { isValid: false, error: 'Ngày không hợp lệ' };
  }

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  dateObj.setHours(0, 0, 0, 0);

  // Check future dates
  if (!allowFuture && dateObj > today) {
    return { isValid: false, error: 'Ngày không được là tương lai' };
  }

  // Check past dates
  if (!allowPast && dateObj < today) {
    return { isValid: false, error: 'Ngày không được là quá khứ' };
  }

  // Check minimum date
  if (minDate) {
    const minDateObj = new Date(minDate);
    minDateObj.setHours(0, 0, 0, 0);
    if (dateObj < minDateObj) {
      return {
        isValid: false,
        error: `Ngày phải sau ${minDateObj.toLocaleDateString('vi-VN')}`
      };
    }
  }

  // Check maximum date
  if (maxDate) {
    const maxDateObj = new Date(maxDate);
    maxDateObj.setHours(0, 0, 0, 0);
    if (dateObj > maxDateObj) {
      return {
        isValid: false,
        error: `Ngày phải trước ${maxDateObj.toLocaleDateString('vi-VN')}`
      };
    }
  }

  return { isValid: true };
};

/**
 * Text Field Validation
 */
export const validateTextField = (
  value: string,
  options?: {
    required?: boolean;
    minLength?: number;
    maxLength?: number;
    pattern?: RegExp;
    patternMessage?: string;
  }
): ValidationResult => {
  const { required = true, minLength, maxLength, pattern, patternMessage } = options || {};

  // Check if empty
  if (!value || !value.trim()) {
    if (required) {
      return { isValid: false, error: 'Trường này không được để trống' };
    }
    return { isValid: true };
  }

  const trimmedValue = value.trim();

  // Check minimum length
  if (minLength && trimmedValue.length < minLength) {
    return { isValid: false, error: `Phải có ít nhất ${minLength} ký tự` };
  }

  // Check maximum length
  if (maxLength && trimmedValue.length > maxLength) {
    return { isValid: false, error: `Không được vượt quá ${maxLength} ký tự` };
  }

  // Check pattern
  if (pattern && !pattern.test(trimmedValue)) {
    return { isValid: false, error: patternMessage || 'Định dạng không hợp lệ' };
  }

  return { isValid: true };
};

/**
 * Number Validation (for quantity, price, etc.)
 */
export const validateNumber = (
  value: string | number,
  options?: {
    required?: boolean;
    min?: number;
    max?: number;
    allowDecimal?: boolean;
    allowNegative?: boolean;
  }
): ValidationResult => {
  const { required = true, min, max, allowDecimal = true, allowNegative = false } = options || {};

  // Check if empty
  if (!value && value !== 0) {
    if (required) {
      return { isValid: false, error: 'Giá trị không được để trống' };
    }
    return { isValid: true };
  }

  // Convert to number
  const numValue = typeof value === 'string' ? parseFloat(value) : value;

  // Check if valid number
  if (isNaN(numValue)) {
    return { isValid: false, error: 'Phải là số hợp lệ' };
  }

  // Check if decimal allowed
  if (!allowDecimal && !Number.isInteger(numValue)) {
    return { isValid: false, error: 'Phải là số nguyên' };
  }

  // Check if negative allowed
  if (!allowNegative && numValue < 0) {
    return { isValid: false, error: 'Không được âm' };
  }

  // Check minimum value
  if (min !== undefined && numValue < min) {
    return { isValid: false, error: `Phải lớn hơn hoặc bằng ${min}` };
  }

  // Check maximum value
  if (max !== undefined && numValue > max) {
    return { isValid: false, error: `Không được vượt quá ${max}` };
  }

  return { isValid: true };
};

/**
 * Price/Currency Validation (for handling BigDecimal from backend)
 */
export const validatePrice = (
  value: string | number,
  options?: {
    required?: boolean;
    min?: number;
    max?: number;
  }
): ValidationResult => {
  return validateNumber(value, {
    ...options,
    allowDecimal: true,
    allowNegative: false,
  });
};

/**
 * Email Validation
 */
export const validateEmail = (email: string): ValidationResult => {
  if (!email || !email.trim()) {
    return { isValid: false, error: 'Email không được để trống' };
  }

  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  
  if (!emailPattern.test(email.trim())) {
    return { isValid: false, error: 'Email không hợp lệ' };
  }

  return { isValid: true };
};

/**
 * Usage Examples:
 * 
 * import { validateVIN, validateMileage, validateDate } from '@/lib/validation';
 * 
 * // VIN validation
 * const vinResult = validateVIN(formData.vin);
 * if (!vinResult.isValid) {
 *   setError('vin', vinResult.error);
 * }
 * 
 * // Mileage validation with minimum
 * const mileageResult = validateMileage(formData.mileage, {
 *   min: vehicleInfo.currentMileage
 * });
 * 
 * // Date validation (no future dates)
 * const dateResult = validateDate(formData.purchaseDate, {
 *   allowFuture: false
 * });
 */
