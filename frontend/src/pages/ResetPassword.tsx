import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Loader2 } from 'lucide-react';
import { z } from 'zod';
import { resetPassword } from '@/api/services';
import { AuthCard } from '@/components/ui/AuthCard';
import { Alert } from '@/components/ui';
import { PasswordField } from '@/components/PasswordField';
import { getApiError } from '@/lib/apiErrors';

const schema = z
  .object({
    password: z.string().min(6, 'Password must be at least 6 characters').max(128),
    confirmPassword: z.string().min(1, 'Please confirm your password'),
  })
  .refine((d) => d.password === d.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  });

type Form = z.infer<typeof schema>;

const ResetPassword = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token') ?? '';
  const [error, setError] = useState(token ? '' : 'Invalid or missing reset link. Request a new one.');

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<Form>({ resolver: zodResolver(schema) });

  const onSubmit = async (data: Form) => {
    if (!token) return;
    try {
      setError('');
      await resetPassword({ token, password: data.password });
      navigate('/login', { replace: true, state: { message: 'Password reset. You can sign in now.' } });
    } catch (err: unknown) {
      setError(getApiError(err, 'Failed to reset password').message);
    }
  };

  return (
    <AuthCard
      title="Set a new password"
      subtitle="Choose a strong password for your account"
      footer={
        <p className="text-center text-sm text-slate-600">
          <Link to="/forgot-password" className="font-semibold text-blue-600 hover:text-blue-700">
            Request a new link
          </Link>
        </p>
      }
    >
      <form className="space-y-5" onSubmit={handleSubmit(onSubmit)} noValidate>
        {error && <Alert variant="error">{error}</Alert>}

        <PasswordField
          label="New password"
          placeholder="At least 6 characters"
          {...register('password')}
          error={errors.password?.message}
          disabled={!token}
        />
        <PasswordField
          label="Confirm password"
          placeholder="Re-enter your new password"
          {...register('confirmPassword')}
          error={errors.confirmPassword?.message}
          disabled={!token}
        />

        <button type="submit" className="btn-primary" disabled={isSubmitting || !token}>
          {isSubmitting ? (
            <>
              <Loader2 className="h-4 w-4 animate-spin" />
              Saving…
            </>
          ) : (
            'Reset password'
          )}
        </button>
      </form>
    </AuthCard>
  );
};

export default ResetPassword;
