import React, { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { getProfile, changePassword, updateProfile } from '@/api/services';
import { User } from '@/types';
import { PageHeader, LoadingState, Alert, SectionPanel } from '@/components/ui';
import { PasswordField } from '@/components/PasswordField';
import { Input } from '@/components/Input';
import { Button } from '@/components/Button';
import { usePageError } from '@/hooks/usePageError';
import { applyApiFieldErrors } from '@/lib/apiErrors';
import { profileSchema, type ProfileForm } from '@/lib/validation/schemas';
import { useAuth } from '@/context/useAuth';
import { z } from 'zod';

const passwordSchema = z
  .object({
    currentPassword: z.string().min(1, 'Current password is required'),
    newPassword: z.string().min(6, 'New password must be at least 6 characters').max(128),
    confirmPassword: z.string().min(1, 'Please confirm your new password'),
  })
  .refine((d) => d.newPassword === d.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  });

type PasswordForm = z.infer<typeof passwordSchema>;

const Profile = () => {
  const { updateUser } = useAuth();
  const [profile, setProfile] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const [profileSuccess, setProfileSuccess] = useState('');
  const [passwordSuccess, setPasswordSuccess] = useState('');
  const { pageError, handlePageError, clearPageError, setPageError } = usePageError();

  const profileForm = useForm<ProfileForm>({ resolver: zodResolver(profileSchema) });
  const passwordForm = useForm<PasswordForm>({ resolver: zodResolver(passwordSchema) });

  useEffect(() => {
    const load = async () => {
      try {
        clearPageError();
        const res = await getProfile();
        if (res.success && res.data) {
          setProfile(res.data);
          updateUser(res.data);
          profileForm.reset({
            firstName: res.data.firstName,
            lastName: res.data.lastName,
            email: res.data.email,
          });
        } else {
          setPageError(res.message || 'Failed to load profile');
        }
      } catch (error) {
        handlePageError(error, 'Failed to load profile');
      } finally {
        setLoading(false);
      }
    };
    void load();
  // eslint-disable-next-line react-hooks/exhaustive-deps -- load once on mount
  }, []);

  const onProfileSubmit = async (data: ProfileForm) => {
    try {
      clearPageError();
      setProfileSuccess('');
      const res = await updateProfile(data);
      if (res.success && res.data) {
        setProfile(res.data);
        updateUser(res.data);
        setProfileSuccess('Your profile has been updated successfully.');
      } else {
        setPageError(res.message || 'Failed to update profile');
      }
    } catch (error) {
      applyApiFieldErrors(error, profileForm.setError);
      handlePageError(error, 'Failed to update profile');
    }
  };

  const onPasswordSubmit = async (data: PasswordForm) => {
    try {
      clearPageError();
      setPasswordSuccess('');
      await changePassword({
        currentPassword: data.currentPassword,
        newPassword: data.newPassword,
      });
      setPasswordSuccess('Your password has been updated successfully.');
      passwordForm.reset();
    } catch (error) {
      applyApiFieldErrors(error, passwordForm.setError);
      handlePageError(error, 'Failed to update password');
    }
  };

  if (loading) return <LoadingState label="Loading profile…" />;

  return (
    <div className="page-stack max-w-2xl">
      <PageHeader
        title="Profile settings"
        description="View and update your account details, and change your password."
      />

      {pageError && <Alert variant="error">{pageError}</Alert>}
      {profileSuccess && <Alert variant="success">{profileSuccess}</Alert>}

      <SectionPanel
        title="Account details"
        description="Update your name and email address"
      >
        <form
          onSubmit={profileForm.handleSubmit(onProfileSubmit)}
          className="space-y-4 px-5 py-5 sm:px-6"
          noValidate
        >
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Input
              label="First name"
              placeholder="Jane"
              {...profileForm.register('firstName')}
              error={profileForm.formState.errors.firstName?.message}
            />
            <Input
              label="Last name"
              placeholder="Doe"
              {...profileForm.register('lastName')}
              error={profileForm.formState.errors.lastName?.message}
            />
          </div>
          <Input
            label="Email"
            type="email"
            placeholder="you@institution.edu"
            {...profileForm.register('email')}
            error={profileForm.formState.errors.email?.message}
          />
          {profile && (
            <dl className="grid grid-cols-1 gap-3 rounded-xl border border-slate-100 bg-slate-50/80 p-4 text-sm sm:grid-cols-2">
              <div>
                <dt className="text-xs font-semibold uppercase tracking-wide text-slate-500">Role</dt>
                <dd className="mt-1 font-medium text-slate-900">{profile.roleName}</dd>
              </div>
              <div>
                <dt className="text-xs font-semibold uppercase tracking-wide text-slate-500">Status</dt>
                <dd className="mt-1 font-medium text-slate-900">
                  {profile.active ? 'Active' : 'Inactive'} ·{' '}
                  {profile.emailVerified ? 'Verified' : 'Unverified'}
                </dd>
              </div>
            </dl>
          )}
          <Button type="submit" isLoading={profileForm.formState.isSubmitting}>
            Save profile
          </Button>
        </form>
      </SectionPanel>

      {passwordSuccess && <Alert variant="success">{passwordSuccess}</Alert>}

      <SectionPanel title="Change password" description="Use a strong password you do not use elsewhere">
        <form
          onSubmit={passwordForm.handleSubmit(onPasswordSubmit)}
          className="space-y-4 px-5 py-5 sm:px-6"
          noValidate
        >
          <PasswordField
            label="Current password"
            placeholder="Enter your current password"
            {...passwordForm.register('currentPassword')}
            error={passwordForm.formState.errors.currentPassword?.message}
          />
          <PasswordField
            label="New password"
            placeholder="At least 6 characters"
            hint="Minimum 6 characters"
            {...passwordForm.register('newPassword')}
            error={passwordForm.formState.errors.newPassword?.message}
          />
          <PasswordField
            label="Confirm new password"
            placeholder="Re-enter your new password"
            {...passwordForm.register('confirmPassword')}
            error={passwordForm.formState.errors.confirmPassword?.message}
          />
          <Button type="submit" isLoading={passwordForm.formState.isSubmitting}>
            Update password
          </Button>
        </form>
      </SectionPanel>
    </div>
  );
};

export default Profile;
