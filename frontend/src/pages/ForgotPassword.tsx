import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Link } from 'react-router-dom';
import { Mail, Loader2 } from 'lucide-react';
import { forgotPassword } from '@/api/services';
import { AuthCard } from '@/components/ui/AuthCard';
import { TextField } from '@/components/ui/TextField';
import { Alert } from '@/components/ui';
import { loginSchema } from '@/lib/validation/schemas';
import { z } from 'zod';
import { getApiError } from '@/lib/apiErrors';

const schema = loginSchema.pick({ email: true });

type Form = z.infer<typeof schema>;

const ForgotPassword = () => {
  const [info, setInfo] = useState('');
  const [error, setError] = useState('');

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<Form>({ resolver: zodResolver(schema) });

  const onSubmit = async (data: Form) => {
    try {
      setError('');
      setInfo('');
      const res = await forgotPassword(data.email);
      setInfo(res.message || 'If an account exists, a reset link has been sent to your email.');
    } catch (err: unknown) {
      setError(getApiError(err, 'Could not send reset email').message);
    }
  };

  return (
    <AuthCard
      title="Forgot password?"
      subtitle="Enter your email and we'll send a reset link"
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
        {info && <Alert variant="success">{info}</Alert>}

        <TextField
          label="Email address"
          type="email"
          placeholder="you@institution.edu"
          autoComplete="email"
          icon={Mail}
          {...register('email')}
          error={errors.email?.message}
        />

        <button type="submit" className="btn-primary" disabled={isSubmitting}>
          {isSubmitting ? (
            <>
              <Loader2 className="h-4 w-4 animate-spin" />
              Sending…
            </>
          ) : (
            'Send reset link'
          )}
        </button>
      </form>
    </AuthCard>
  );
};

export default ForgotPassword;
