export type ErrorCode =
  | 'VALIDATION_ERROR'
  | 'RESOURCE_NOT_FOUND'
  | 'CONFLICT'
  | 'UNAUTHORIZED'
  | 'FORBIDDEN'
  | 'BAD_REQUEST'
  | 'INTERNAL_ERROR'
  | 'SERVICE_UNAVAILABLE'
  | 'NETWORK_ERROR'
  | 'UNKNOWN';

export interface ApiErrorBody {
  success?: boolean;
  message?: string;
  errors?: string[];
  errorCode?: ErrorCode | string;
  status?: number;
  timestamp?: string;
  path?: string;
}

export interface NormalizedApiError {
  message: string;
  errorCode: ErrorCode;
  status?: number;
  fieldErrors: Record<string, string>;
  isNetworkError: boolean;
  isAuthError: boolean;
  isForbidden: boolean;
  raw?: ApiErrorBody;
}
