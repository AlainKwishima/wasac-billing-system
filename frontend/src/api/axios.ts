import axios, { type AxiosError } from 'axios';
import { isAuthApiCall, isAuthPage } from '@/lib/apiErrors';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1';

export const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000,
});

axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

axiosInstance.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    const status = error.response?.status;

    if (status === 401 && !isAuthPage() && !isAuthApiCall(error)) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      const returnUrl = encodeURIComponent(window.location.pathname + window.location.search);
      window.location.href = `/login?returnUrl=${returnUrl}`;
    }

    if (import.meta.env.DEV) {
      const data = error.response?.data as { message?: string; errorCode?: string } | undefined;
      console.error('[HTTP]', status ?? 'network', data?.errorCode ?? error.code, data?.message ?? error.message);
    }

    return Promise.reject(error);
  }
);
