import { axiosInstance } from './axios';
import {
  ApiResponse,
  AuthResponse,
  DashboardSummary,
  Department,
  Notification,
  RegisterResponse,
  Resource,
  Transaction,
  User,
} from '@/types';

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  firstName: string;
  lastName: string;
  email: string;
  nationalId: string;
  phone: string;
  address: string;
  password: string;
}

export interface DepartmentPayload {
  name: string;
  description: string;
}

export interface ResourcePayload {
  name: string;
  code: string;
  description: string;
  status: string;
  departmentId: number;
}

export interface TransactionPayload {
  userId: number;
  resourceId: number;
}

// Auth Services
export const login = async (data: LoginPayload): Promise<ApiResponse<AuthResponse>> => {
  const response = await axiosInstance.post('/auth/login', data);
  return response.data;
};

export const register = async (data: RegisterPayload): Promise<ApiResponse<RegisterResponse>> => {
  const response = await axiosInstance.post('/auth/register', data);
  return response.data;
};

export const verifyEmail = async (data: {
  email: string;
  code: string;
}): Promise<ApiResponse<AuthResponse>> => {
  const response = await axiosInstance.post('/auth/verify-email', data);
  return response.data;
};

export const resendVerification = async (email: string): Promise<ApiResponse<null>> => {
  const response = await axiosInstance.post('/auth/resend-verification', { email });
  return response.data;
};

export const forgotPassword = async (email: string): Promise<ApiResponse<null>> => {
  const response = await axiosInstance.post('/auth/forgot-password', { email });
  return response.data;
};

export const resetPassword = async (data: {
  token: string;
  password: string;
}): Promise<ApiResponse<null>> => {
  const response = await axiosInstance.post('/auth/reset-password', data);
  return response.data;
};

export const getProfile = async (): Promise<ApiResponse<User>> => {
  const response = await axiosInstance.get('/profile/me');
  return response.data;
};

export const updateProfile = async (data: {
  firstName: string;
  lastName: string;
  email: string;
}): Promise<ApiResponse<User>> => {
  const response = await axiosInstance.patch('/profile/me', data);
  return response.data;
};

export const changePassword = async (data: {
  currentPassword: string;
  newPassword: string;
}): Promise<ApiResponse<null>> => {
  const response = await axiosInstance.patch('/profile/password', data);
  return response.data;
};

// User Services
export const getUsers = async (): Promise<ApiResponse<User[]>> => {
  const response = await axiosInstance.get('/users');
  return response.data;
};

export const createUser = async (data: {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  roleName: string;
  emailVerified: boolean;
  active: boolean;
}): Promise<ApiResponse<User>> => {
  const response = await axiosInstance.post('/users', data);
  return response.data;
};

export const updateUser = async (
  id: number,
  data: Partial<{
    firstName: string;
    lastName: string;
    email: string;
    password: string;
    roleName: string;
    emailVerified: boolean;
    active: boolean;
  }>
): Promise<ApiResponse<User>> => {
  const response = await axiosInstance.put(`/users/${id}`, data);
  return response.data;
};

export const setUserActive = async (id: number, active: boolean): Promise<ApiResponse<User>> => {
  const response = await axiosInstance.patch(`/users/${id}/status`, { active });
  return response.data;
};

export const deleteUser = async (id: number): Promise<ApiResponse<null>> => {
  const response = await axiosInstance.delete(`/users/${id}`);
  return response.data;
};

// Notification Services
export const getNotifications = async (): Promise<ApiResponse<Notification[]>> => {
  const response = await axiosInstance.get('/notifications');
  return response.data;
};

export const getUnreadNotificationCount = async (): Promise<ApiResponse<{ count: number }>> => {
  const response = await axiosInstance.get('/notifications/unread-count');
  return response.data;
};

export const markNotificationRead = async (id: number): Promise<ApiResponse<Notification>> => {
  const response = await axiosInstance.patch(`/notifications/${id}/read`);
  return response.data;
};

export const markAllNotificationsRead = async (): Promise<ApiResponse<null>> => {
  const response = await axiosInstance.patch('/notifications/read-all');
  return response.data;
};

// Department Services
export const getDepartments = async (): Promise<ApiResponse<Department[]>> => {
  const response = await axiosInstance.get('/departments');
  return response.data;
};

export const createDepartment = async (data: DepartmentPayload): Promise<ApiResponse<Department>> => {
  const response = await axiosInstance.post('/departments', data);
  return response.data;
};

// Resource Services
export const getResources = async (): Promise<ApiResponse<Resource[]>> => {
  const response = await axiosInstance.get('/resources');
  return response.data;
};

export const createResource = async (data: ResourcePayload): Promise<ApiResponse<Resource>> => {
  const response = await axiosInstance.post('/resources', data);
  return response.data;
};

// Transaction Services
export const getTransactions = async (): Promise<ApiResponse<Transaction[]>> => {
  const response = await axiosInstance.get('/transactions');
  return response.data;
};

export const createTransaction = async (data: TransactionPayload): Promise<ApiResponse<Transaction>> => {
  const response = await axiosInstance.post('/transactions', data);
  return response.data;
};

export const updateTransactionStatus = async (id: number, status: string): Promise<ApiResponse<Transaction>> => {
  const response = await axiosInstance.patch(`/transactions/${id}/status`, null, {
    params: { status }
  });
  return response.data;
};

// Dashboard Services
export const getDashboardSummary = async (): Promise<ApiResponse<DashboardSummary>> => {
  const response = await axiosInstance.get('/dashboard');
  return response.data;
};
