import type { AxiosError } from 'axios';
import {
  NETWORK_ERROR_MESSAGE,
  UNKNOWN_ERROR_MESSAGE,
  messageForCode,
  messageForStatus,
} from './messages';
import type { ApiErrorBody, ErrorCode, NormalizedApiError } from './types';

export function parseFieldErrors(errors?: string[]): Record<string, string> {
  const map: Record<string, string> = {};
  if (!errors) return map;

  for (const entry of errors) {
    const separator = entry.indexOf(': ');
    if (separator > 0) {
      map[entry.slice(0, separator)] = entry.slice(separator + 2);
    }
  }
  return map;
}

function toErrorCode(value?: string, status?: number): ErrorCode {
  const known: ErrorCode[] = [
    'VALIDATION_ERROR',
    'RESOURCE_NOT_FOUND',
    'CONFLICT',
    'UNAUTHORIZED',
    'FORBIDDEN',
    'BAD_REQUEST',
    'INTERNAL_ERROR',
    'SERVICE_UNAVAILABLE',
  ];
  if (value && known.includes(value as ErrorCode)) {
    return value as ErrorCode;
  }
  if (status === 401) return 'UNAUTHORIZED';
  if (status === 403) return 'FORBIDDEN';
  if (status === 404) return 'RESOURCE_NOT_FOUND';
  if (status === 409) return 'CONFLICT';
  if (status === 400 || status === 422) return 'VALIDATION_ERROR';
  if (status != null && status >= 500) return 'INTERNAL_ERROR';
  return 'UNKNOWN';
}

function pickUserMessage(body: ApiErrorBody | undefined, status?: number, code?: ErrorCode): string {
  if (body?.message && !looksTechnical(body.message)) {
    return body.message;
  }
  return (
    messageForCode(code) ??
    messageForStatus(status) ??
    messageForStatus(body?.status) ??
    UNKNOWN_ERROR_MESSAGE
  );
}

function looksTechnical(message: string): boolean {
  const lower = message.toLowerCase();
  return (
    lower.includes('exception') ||
    lower.includes('jdbc') ||
    lower.includes('sql') ||
    lower.includes('stack') ||
    lower.includes('internal server error:') ||
    message.length > 300
  );
}

export function normalizeApiError(error: unknown, fallback = UNKNOWN_ERROR_MESSAGE): NormalizedApiError {
  const axiosErr = error as AxiosError<ApiErrorBody>;

  if (!axiosErr.response) {
    const isNetwork =
      axiosErr.code === 'ERR_NETWORK' ||
      axiosErr.code === 'ECONNABORTED' ||
      axiosErr.message?.includes('Network Error');
    return {
      message: isNetwork ? NETWORK_ERROR_MESSAGE : fallback,
      errorCode: isNetwork ? 'NETWORK_ERROR' : 'UNKNOWN',
      fieldErrors: {},
      isNetworkError: Boolean(isNetwork),
      isAuthError: false,
      isForbidden: false,
    };
  }

  const body = axiosErr.response.data;
  const status = body?.status ?? axiosErr.response.status;
  const errorCode = toErrorCode(body?.errorCode, status);
  const fieldErrors = parseFieldErrors(body?.errors);
  const hasFieldErrors = Object.keys(fieldErrors).length > 0;

  let message = pickUserMessage(body, status, errorCode);
  if (hasFieldErrors && errorCode === 'VALIDATION_ERROR') {
    message = body?.message && !looksTechnical(body.message) ? body.message : 'Please correct the highlighted fields.';
  }

  return {
    message,
    errorCode,
    status,
    fieldErrors,
    isNetworkError: false,
    isAuthError: status === 401,
    isForbidden: status === 403,
    raw: body,
  };
}

export function isAuthPage(): boolean {
  const path = window.location.pathname;
  return ['/login', '/register', '/verify-email'].some((p) => path.startsWith(p));
}

export function isAuthApiCall(error: unknown): boolean {
  const axiosErr = error as AxiosError;
  const url = axiosErr.config?.url ?? '';
  return url.includes('/auth/login') || url.includes('/auth/register') || url.includes('/auth/verify-email');
}
