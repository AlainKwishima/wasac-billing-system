import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { registerSchema, type RegisterForm } from '@/lib/validation/schemas';
import { applyApiFieldErrors, getApiError } from '@/lib/apiErrors';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, User, Loader2, Phone, IdCard, MapPin } from 'lucide-react';
import { PasswordField } from '@/components/PasswordField';
import { register as registerService } from '@/api/services';
import { AuthCard } from '@/components/ui/AuthCard';
import { TextField } from '@/components/ui/TextField';
import { Alert } from '@/components/ui';

const Register = () => {
  const navigate = useNavigate();
  const [error, setError] = useState('');

  const {
    register,
    handleSubmit,
    setError: setFieldError,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
  });

  const onSubmit = async (data: RegisterForm) => {
    try {
      setError('');
      const res = await registerService(data);
      if (res.success) {
        navigate(`/verify-email?email=${encodeURIComponent(res.data.email)}`);
      } else {
        setError(res.message);
      }
    } catch (err: unknown) {
      applyApiFieldErrors(err, setFieldError);
      setError(getApiError(err, 'Failed to register').message);
    }
  };

  return (
    <AuthCard
      title="Create your account"
      subtitle="We'll send a verification code to your email"
      footer={
        <p className="text-center text-sm text-slate-600">
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-blue-600 hover:text-blue-700">
            Sign in
          </Link>
        </p>
      }
    >
      <form className="space-y-5" onSubmit={handleSubmit(onSubmit)} noValidate>
        {error && <Alert variant="error">{error}</Alert>}

        <div className="grid grid-cols-1 gap-5 sm:grid-cols-2">
          <TextField
            label="First name"
            id="firstName"
            placeholder="Jane"
            icon={User}
            {...register('firstName')}
            error={errors.firstName?.message}
          />
          <TextField
            label="Last name"
            id="lastName"
            placeholder="Doe"
            icon={User}
            {...register('lastName')}
            error={errors.lastName?.message}
          />
        </div>

        <div className="grid grid-cols-1 gap-5 sm:grid-cols-2">
          <TextField
            label="National ID"
            id="nationalId"
            placeholder="1199887766554433"
            icon={IdCard}
            {...register('nationalId')}
            error={errors.nationalId?.message}
          />
          <TextField
            label="Phone number"
            id="phone"
            placeholder="+250788123456"
            icon={Phone}
            {...register('phone')}
            error={errors.phone?.message}
          />
        </div>

        <TextField
          label="Email address"
          id="email"
          type="email"
          placeholder="you@institution.edu"
          icon={Mail}
          {...register('email')}
          error={errors.email?.message}
        />

        <TextField
          label="Address"
          id="address"
          placeholder="KG 15 Ave, Kigali, Rwanda"
          icon={MapPin}
          {...register('address')}
          error={errors.address?.message}
        />

        <PasswordField
          label="Password"
          id="password"
          placeholder="At least 6 characters"
          hint="Minimum 6 characters"
          {...register('password')}
          error={errors.password?.message}
        />

        <button type="submit" className="btn-primary mt-2" disabled={isSubmitting}>
          {isSubmitting ? (
            <>
              <Loader2 className="h-4 w-4 animate-spin" />
              Creating account...
            </>
          ) : (
            'Create account'
          )}
        </button>
      </form>
    </AuthCard>
  );
};

export default Register;
