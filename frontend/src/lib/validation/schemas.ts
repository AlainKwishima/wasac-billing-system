import { z } from 'zod';

const namePattern = /^[\p{L}][\p{L}\s'.-]{1,79}$/u;
const resourceCodePattern = /^[A-Z0-9][A-Z0-9_-]{1,49}$/;

export const loginSchema = z.object({
  email: z.string().trim().min(1, 'Email is required').email('Invalid email address'),
  password: z
    .string()
    .min(6, 'Password must be at least 6 characters')
    .max(128, 'Password must be at most 128 characters'),
});

export const registerSchema = z.object({
  firstName: z
    .string()
    .trim()
    .min(2, 'First name must be at least 2 characters')
    .max(80, 'First name is too long')
    .regex(namePattern, 'First name contains invalid characters'),
  lastName: z
    .string()
    .trim()
    .min(2, 'Last name must be at least 2 characters')
    .max(80, 'Last name is too long')
    .regex(namePattern, 'Last name contains invalid characters'),
  email: z.string().trim().min(1, 'Email is required').email('Invalid email address'),
  nationalId: z
    .string()
    .trim()
    .min(16, 'National ID must be 16 digits')
    .max(16, 'National ID must be 16 digits')
    .regex(/^[0-9]{16}$/, 'National ID must contain digits only'),
  phone: z
    .string()
    .trim()
    .min(9, 'Phone number is required')
    .max(15, 'Phone number is too long')
    .regex(/^\+?[0-9]{9,15}$/, 'Invalid phone number'),
  address: z
    .string()
    .trim()
    .min(5, 'Address must be at least 5 characters')
    .max(500, 'Address is too long'),
  password: z
    .string()
    .min(6, 'Password must be at least 6 characters')
    .max(128, 'Password must be at most 128 characters'),
});

export const verifyEmailSchema = z.object({
  email: z.string().trim().min(1, 'Email is required').email('Invalid email address'),
  code: z
    .string()
    .trim()
    .min(4, 'Enter your verification code')
    .max(10, 'Verification code is too long')
    .regex(/^[0-9]+$/, 'Verification code must contain digits only'),
});

export const departmentSchema = z.object({
  name: z
    .string()
    .trim()
    .min(2, 'Department name must be at least 2 characters')
    .max(80, 'Department name is too long')
    .regex(namePattern, 'Department name contains invalid characters'),
  description: z
    .string()
    .trim()
    .min(2, 'Description must be at least 2 characters')
    .max(500, 'Description must be at most 500 characters'),
});

export const resourceSchema = z.object({
  name: z
    .string()
    .trim()
    .min(2, 'Resource name must be at least 2 characters')
    .max(80, 'Resource name is too long')
    .regex(namePattern, 'Resource name contains invalid characters'),
  code: z
    .string()
    .trim()
    .toUpperCase()
    .min(2, 'Code must be at least 2 characters')
    .max(50, 'Code is too long')
    .regex(resourceCodePattern, 'Use uppercase letters, numbers, hyphens, or underscores'),
  description: z
    .string()
    .trim()
    .min(2, 'Description must be at least 2 characters')
    .max(500, 'Description must be at most 500 characters'),
  departmentId: z.string().min(1, 'Department is required'),
  status: z.enum(['AVAILABLE', 'UNAVAILABLE', 'MAINTENANCE'], {
    message: 'Select a valid status',
  }),
});

export const transactionSchema = z
  .object({
    userId: z.string().optional(),
    resourceId: z.string().min(1, 'Resource is required'),
  })
  .superRefine((data, ctx) => {
    if (data.userId !== undefined && data.userId !== '' && data.userId.length < 1) {
      ctx.addIssue({ code: 'custom', message: 'User is required', path: ['userId'] });
    }
  });

const roleEnum = z.enum(['USER', 'STAFF', 'ADMIN']);

export const userFormSchema = z
  .object({
    firstName: z
      .string()
      .trim()
      .min(2, 'First name must be at least 2 characters')
      .max(80, 'First name is too long')
      .regex(namePattern, 'First name contains invalid characters'),
    lastName: z
      .string()
      .trim()
      .min(2, 'Last name must be at least 2 characters')
      .max(80, 'Last name is too long')
      .regex(namePattern, 'Last name contains invalid characters'),
    email: z.string().trim().min(1, 'Email is required').email('Invalid email address'),
    password: z.string().max(128, 'Password must be at most 128 characters'),
    roleName: roleEnum,
    emailVerified: z.enum(['true', 'false']),
    active: z.enum(['true', 'false']),
  })
  .superRefine((data, ctx) => {
    if (data.password.length > 0 && data.password.length < 6) {
      ctx.addIssue({
        code: 'custom',
        message: 'Password must be at least 6 characters',
        path: ['password'],
      });
    }
  });

export const profileSchema = z.object({
  firstName: z
    .string()
    .trim()
    .min(2, 'First name must be at least 2 characters')
    .max(80, 'First name is too long')
    .regex(namePattern, 'First name contains invalid characters'),
  lastName: z
    .string()
    .trim()
    .min(2, 'Last name must be at least 2 characters')
    .max(80, 'Last name is too long')
    .regex(namePattern, 'Last name contains invalid characters'),
  email: z.string().trim().min(1, 'Email is required').email('Invalid email address'),
});

export type LoginForm = z.infer<typeof loginSchema>;
export type RegisterForm = z.infer<typeof registerSchema>;
export type VerifyEmailForm = z.infer<typeof verifyEmailSchema>;
export type DepartmentForm = z.infer<typeof departmentSchema>;
export type ResourceForm = z.infer<typeof resourceSchema>;
export type TransactionForm = z.infer<typeof transactionSchema>;
export type UserForm = z.infer<typeof userFormSchema>;
export type ProfileForm = z.infer<typeof profileSchema>;
