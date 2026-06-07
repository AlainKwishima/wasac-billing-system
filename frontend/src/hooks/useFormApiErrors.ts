import { useState } from 'react';
import type { FieldValues, UseFormSetError } from 'react-hook-form';
import { applyApiFieldErrors, getApiErrorMessage } from '@/lib/apiErrors';

export function useFormApiErrors<T extends FieldValues>() {
  const [formError, setFormError] = useState('');

  const clearFormError = () => setFormError('');

  const handleApiError = (
    error: unknown,
    setError: UseFormSetError<T>,
    fallback = 'Something went wrong',
    fieldMap?: Parameters<typeof applyApiFieldErrors<T>>[2]
  ) => {
    const message = getApiErrorMessage(error, fallback);
    applyApiFieldErrors(error, setError, fieldMap);
    setFormError(message);
  };

  return { formError, setFormError, clearFormError, handleApiError };
}
