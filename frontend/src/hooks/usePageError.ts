import { useCallback, useState } from 'react';
import { getApiError } from '@/lib/apiErrors';
import type { NormalizedApiError } from '@/lib/errors/types';

export function usePageError() {
  const [pageError, setPageError] = useState('');
  const [lastError, setLastError] = useState<NormalizedApiError | null>(null);

  const clearPageError = useCallback(() => {
    setPageError('');
    setLastError(null);
  }, []);

  const handlePageError = useCallback((error: unknown, fallback = 'Something went wrong') => {
    const normalized = getApiError(error, fallback);
    setLastError(normalized);
    setPageError(normalized.message);
    if (import.meta.env.DEV) {
      console.error('[API]', normalized.message, normalized);
    }
    return normalized;
  }, []);

  return { pageError, lastError, clearPageError, handlePageError, setPageError };
}
