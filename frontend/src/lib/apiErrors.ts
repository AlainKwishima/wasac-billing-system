import type { FieldValues, Path, UseFormSetError } from 'react-hook-form';
import { normalizeApiError } from '@/lib/errors/normalizeApiError';
import type { NormalizedApiError } from '@/lib/errors/types';

export type { NormalizedApiError, ApiErrorBody, ErrorCode } from '@/lib/errors/types';
export { parseFieldErrors, normalizeApiError, isAuthPage, isAuthApiCall } from '@/lib/errors/normalizeApiError';

export function getApiError(error: unknown, fallback?: string): NormalizedApiError {
  return normalizeApiError(error, fallback);
}

export function getApiErrorMessage(error: unknown, fallback = 'Something went wrong'): string {
  return normalizeApiError(error, fallback).message;
}

export function applyApiFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  fieldMap?: Partial<Record<string, Path<T>>>
): string {
  const normalized = normalizeApiError(error);

  for (const [apiField, message] of Object.entries(normalized.fieldErrors)) {
    const formField = (fieldMap?.[apiField] ?? apiField) as Path<T>;
    setError(formField, { type: 'server', message });
  }

  return normalized.message;
}
