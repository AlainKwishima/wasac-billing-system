import type { ErrorCode } from './types';

const STATUS_MESSAGES: Record<number, string> = {
  400: 'The request was invalid. Please check your input and try again.',
  401: 'Please sign in to continue.',
  403: 'You do not have permission to perform this action.',
  404: 'The requested resource was not found.',
  409: 'This conflicts with existing data.',
  422: 'Please correct the highlighted fields.',
  500: 'Something went wrong on our side. Please try again later.',
  503: 'The service is temporarily unavailable. Please try again later.',
};

const CODE_MESSAGES: Partial<Record<ErrorCode, string>> = {
  VALIDATION_ERROR: 'Please correct the highlighted fields.',
  RESOURCE_NOT_FOUND: 'The requested resource was not found.',
  CONFLICT: 'This conflicts with existing data.',
  UNAUTHORIZED: 'Please sign in to continue.',
  FORBIDDEN: 'You do not have permission to perform this action.',
  INTERNAL_ERROR: 'Something went wrong. Please try again later.',
  SERVICE_UNAVAILABLE: 'The service is temporarily unavailable. Please try again later.',
  NETWORK_ERROR: 'Cannot reach the server. Check your connection and ensure the backend is running.',
};

export function messageForStatus(status?: number): string | undefined {
  if (status == null) return undefined;
  return STATUS_MESSAGES[status];
}

export function messageForCode(code?: ErrorCode): string | undefined {
  if (!code) return undefined;
  return CODE_MESSAGES[code];
}

export const NETWORK_ERROR_MESSAGE =
  'Cannot reach the server. Ensure the backend is running at http://localhost:8080';

export const UNKNOWN_ERROR_MESSAGE = 'Something went wrong. Please try again.';
