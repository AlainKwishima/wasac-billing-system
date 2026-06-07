export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  roleName: string;
  emailVerified: boolean;
  active: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export type NotificationType =
  | 'ACCOUNT_VERIFICATION'
  | 'ROLE_CHANGE'
  | 'ACCOUNT_STATUS'
  | 'TRANSACTION_UPDATE'
  | 'SYSTEM_ANNOUNCEMENT'
  | 'MAINTENANCE'
  | 'REMINDER';

export interface Notification {
  id: number;
  title: string;
  message: string;
  type: NotificationType;
  read: boolean;
  referenceType?: string | null;
  referenceId?: number | null;
  createdAt: string;
  readAt?: string | null;
}

export interface RegisterResponse {
  email: string;
  message: string;
  requiresVerification: boolean;
}

export interface Department {
  id: number;
  name: string;
  description: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Resource {
  id: number;
  code: string;
  name: string;
  description: string;
  status: 'AVAILABLE' | 'UNAVAILABLE' | 'MAINTENANCE';
  department: Department;
  createdAt?: string;
  updatedAt?: string;
}

export interface Transaction {
  id: number;
  user: User;
  resource: Resource;
  transactionDate: string;
  returnDate?: string;
  status: 'PENDING' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  createdAt?: string;
  updatedAt?: string;
}

export interface DashboardSummary {
  role: string;
  totalUsers: number;
  totalDepartments: number;
  totalResources: number;
  totalTransactions: number;
  myTransactions: number;
  availableResources: number;
  transactionsByStatus: Record<string, number>;
  myTransactionsByStatus: Record<string, number>;
  resourcesByStatus: Record<string, number>;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: string[];
  errorCode?: string;
  status?: number;
  timestamp?: string;
  path?: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}
