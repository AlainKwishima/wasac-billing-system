import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { loginSchema, type LoginForm } from '@/lib/validation/schemas';
import { applyApiFieldErrors, getApiError } from '@/lib/apiErrors';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, Loader2 } from 'lucide-react';
import { PasswordField } from '@/components/PasswordField';
import { useAuth } from '@/context/useAuth';
import { login as loginService } from '@/api/services';
import { AuthCard } from '@/components/ui/AuthCard';
import { TextField } from '@/components/ui/TextField';
import { Alert } from '@/components/ui';

const Login = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [authError, setAuthError] = useState<React.ReactNode>('');

  const {
    register,
    handleSubmit,
    setError: setFieldError,
    formState: { errors, isSubmitting },
  } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (data: LoginForm) => {
    try {
      setAuthError('');
      const res = await loginService(data);
      if (res.success) {
        login(res.data.token, res.data.user);
        navigate('/dashboard');
      } else {
        setAuthError(res.message);
      }
    } catch (err: unknown) {
      applyApiFieldErrors(err, setFieldError);
      const normalized = getApiError(err, 'Failed to login. Please try again.');
      if (normalized.message.toLowerCase().includes('verify')) {
        setAuthError(
          <>
            {normalized.message}{' '}
            <Link to="/verify-email" className="font-semibold underline">
              Verify email
            </Link>
          </>
        );
      } else {
        setAuthError(normalized.message);
      }
    }
  };

  return (
    <AuthCard
      title="Sign in to IMS"
      subtitle="Access your institution management workspace"
      footer={
        <p className="text-center text-sm text-slate-600">
          Don&apos;t have an account?{' '}
          <Link
            to="/register"
            className="font-semibold text-blue-600 transition-colors hover:text-blue-700 focus-visible:rounded focus-visible:underline"
          >
            Create account
          </Link>
        </p>
      }
    >
      <form className="space-y-5" onSubmit={handleSubmit(onSubmit)} noValidate>
        {authError && <Alert variant="error">{authError}</Alert>}

        <TextField
          label="Email address"
          id="email"
          type="email"
          autoComplete="email"
          placeholder="you@institution.edu"
          icon={Mail}
          {...register('email')}
          error={errors.email?.message}
        />

        <PasswordField
          label="Password"
          id="password"
          autoComplete="current-password"
          placeholder="Enter your password"
          {...register('password')}
          error={errors.password?.message}
        />

        <div className="flex justify-end">
          <Link to="/forgot-password" className="text-sm font-semibold text-blue-600 hover:text-blue-700">
            Forgot password?
          </Link>
        </div>

        <button type="submit" className="btn-primary mt-2" disabled={isSubmitting}>
          {isSubmitting ? (
            <>
              <Loader2 className="h-4 w-4 animate-spin" aria-hidden />
              Signing in…
            </>
          ) : (
            'Sign in'
          )}
        </button>
      </form>
    </AuthCard>
  );
};

export default Login;
