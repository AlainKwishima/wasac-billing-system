import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { verifyEmailSchema, type VerifyEmailForm } from '@/lib/validation/schemas';
import { applyApiFieldErrors, getApiError } from '@/lib/apiErrors';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { KeyRound, Loader2, Mail } from 'lucide-react';
import { useAuth } from '@/context/useAuth';
import { verifyEmail, resendVerification } from '@/api/services';
import { AuthCard } from '@/components/ui/AuthCard';
import { TextField } from '@/components/ui/TextField';
import { Alert } from '@/components/ui';

const VerifyEmail = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [resending, setResending] = useState(false);

  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors, isSubmitting },
    setError: setFieldError,
  } = useForm<VerifyEmailForm>({
    resolver: zodResolver(verifyEmailSchema),
    defaultValues: { email: searchParams.get('email') ?? '' },
  });

  const onSubmit = async (data: VerifyEmailForm) => {
    try {
      setError('');
      setInfo('');
      const res = await verifyEmail({ email: data.email.trim(), code: data.code.trim() });
      if (res.success) {
        login(res.data.token, res.data.user);
        navigate('/dashboard');
      } else {
        setError(res.message);
      }
    } catch (err: unknown) {
      applyApiFieldErrors(err, setFieldError);
      setError(getApiError(err, 'Verification failed').message);
    }
  };

  const handleResend = async () => {
    const email = getValues('email');
    if (!email) {
      setError('Enter your email address first');
      return;
    }
    try {
      setResending(true);
      setError('');
      const res = await resendVerification(email.trim());
      setInfo(res.message || 'A new code has been sent to your email.');
    } catch (err: unknown) {
      setError(getApiError(err, 'Could not resend code').message);
    } finally {
      setResending(false);
    }
  };

  return (
    <AuthCard
      title="Verify your email"
      subtitle="Enter the 6-digit code we sent to your inbox"
      footer={
        <p className="text-center text-sm text-slate-600">
          <Link to="/login" className="font-semibold text-blue-600 hover:text-blue-700">
            Back to sign in
          </Link>
        </p>
      }
    >
      <form className="space-y-5" onSubmit={handleSubmit(onSubmit)} noValidate>
        {error && <Alert variant="error">{error}</Alert>}
        {info && <Alert variant="info">{info}</Alert>}

        <TextField
          label="Email address"
          id="email"
          type="email"
          icon={Mail}
          {...register('email')}
          error={errors.email?.message}
        />

        <TextField
          label="Verification code"
          id="code"
          inputMode="numeric"
          autoComplete="one-time-code"
          placeholder="123456"
          icon={KeyRound}
          {...register('code')}
          error={errors.code?.message}
        />

        <button type="submit" className="btn-primary" disabled={isSubmitting}>
          {isSubmitting ? (
            <>
              <Loader2 className="h-4 w-4 animate-spin" />
              Verifying…
            </>
          ) : (
            'Verify and continue'
          )}
        </button>

        <button
          type="button"
          className="btn-secondary w-full"
          onClick={handleResend}
          disabled={resending}
        >
          {resending ? 'Sending…' : 'Resend verification code'}
        </button>
      </form>
    </AuthCard>
  );
};

export default VerifyEmail;
