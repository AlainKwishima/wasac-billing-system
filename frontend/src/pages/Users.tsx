import React, { useCallback, useEffect, useState } from 'react';
import {
  getUsers,
  createUser,
  updateUser,
  setUserActive,
  deleteUser,
} from '@/api/services';
import { User } from '@/types';
import { Plus, Pencil, Trash2, UserCheck, UserX } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/Button';
import { Input } from '@/components/Input';
import { PasswordField } from '@/components/PasswordField';
import { Select } from '@/components/Select';
import {
  PageHeader,
  LoadingState,
  Modal,
  SectionPanel,
  DataTable,
  DataTableHead,
  DataTableHeadCell,
  DataTableBody,
  DataTableRow,
  DataTableCell,
  DataTableEmpty,
  StatusBadge,
  Alert,
} from '@/components/ui';
import { useAuth } from '@/context/useAuth';
import { userFormSchema, type UserForm } from '@/lib/validation/schemas';
import { useFormApiErrors } from '@/hooks/useFormApiErrors';
import { usePageError } from '@/hooks/usePageError';

const ROLES = [
  { value: 'USER', label: 'User' },
  { value: 'STAFF', label: 'Staff' },
  { value: 'ADMIN', label: 'Admin' },
];

const Users = () => {
  const { user: currentUser } = useAuth();
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<User | null>(null);
  const { formError, clearFormError, handleApiError } = useFormApiErrors<UserForm>();
  const { pageError, handlePageError, clearPageError } = usePageError();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<UserForm>({
    resolver: zodResolver(userFormSchema),
    defaultValues: {
      firstName: '',
      lastName: '',
      email: '',
      password: '',
      roleName: 'USER',
      emailVerified: 'true',
      active: 'true',
    },
  });

  const fetchUsers = useCallback(async () => {
    try {
      const res = await getUsers();
      if (res.success) setUsers(res.data);
    } catch (error) {
      handlePageError(error, 'Failed to load users');
    } finally {
      setLoading(false);
    }
  }, [handlePageError]);

  useEffect(() => {
    void fetchUsers();
  }, [fetchUsers]);

  const openCreate = () => {
    setEditing(null);
    clearFormError();
    reset({
      firstName: '',
      lastName: '',
      email: '',
      password: '',
      roleName: 'USER',
      emailVerified: 'true',
      active: 'true',
    });
    setModalOpen(true);
  };

  const openEdit = (user: User) => {
    setEditing(user);
    clearFormError();
    reset({
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email,
      password: '',
      roleName: user.roleName as UserForm['roleName'],
      emailVerified: user.emailVerified ? 'true' : 'false',
      active: user.active ? 'true' : 'false',
    });
    setModalOpen(true);
  };

  const onSubmit = async (data: UserForm) => {
    try {
      clearFormError();
      if (!editing && !data.password.trim()) {
        setError('password', { type: 'manual', message: 'Password is required' });
        return;
      }
      const payload = {
        firstName: data.firstName,
        lastName: data.lastName,
        email: data.email,
        roleName: data.roleName,
        emailVerified: data.emailVerified === 'true',
        active: data.active === 'true',
      };

      if (editing) {
        await updateUser(editing.id, {
          ...payload,
          ...(data.password ? { password: data.password } : {}),
        });
      } else {
        await createUser({ ...payload, password: data.password });
      }

      setModalOpen(false);
      await fetchUsers();
    } catch (error) {
      handleApiError(error, setError, 'Failed to save user');
    }
  };

  const toggleActive = async (user: User) => {
    try {
      clearPageError();
      await setUserActive(user.id, !user.active);
      await fetchUsers();
    } catch (error) {
      handlePageError(error, 'Failed to update status');
    }
  };

  const handleDelete = async (user: User) => {
    if (!window.confirm(`Delete ${user.firstName} ${user.lastName}?`)) return;
    try {
      clearPageError();
      await deleteUser(user.id);
      await fetchUsers();
    } catch (error) {
      handlePageError(error, 'Failed to delete user');
    }
  };

  if (loading) {
    return <LoadingState label="Loading users…" />;
  }

  return (
    <div className="page-stack">
      <PageHeader
        title="Users Management"
        description="Create, update, activate, deactivate, and assign roles to accounts."
        action={
          <Button size="sm" onClick={openCreate}>
            <Plus className="h-4 w-4" />
            New User
          </Button>
        }
      />

      {pageError && <Alert variant="error">{pageError}</Alert>}

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editing ? 'Edit User' : 'Create User'}
        description={editing ? 'Update account details and permissions' : 'Provision a new system account'}
        className="sm:max-w-xl"
      >
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
          {formError && <Alert variant="error">{formError}</Alert>}
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Input
              label="First name"
              placeholder="First name"
              {...register('firstName')}
              error={errors.firstName?.message}
            />
            <Input
              label="Last name"
              placeholder="Last name"
              {...register('lastName')}
              error={errors.lastName?.message}
            />
            <Input
              label="Email"
              type="email"
              placeholder="user@institution.edu"
              className="sm:col-span-2"
              {...register('email')}
              error={errors.email?.message}
            />
            <PasswordField
              label={editing ? 'New password (optional)' : 'Password'}
              placeholder={editing ? 'Leave blank to keep unchanged' : 'At least 6 characters'}
              className="sm:col-span-2"
              hint={editing ? 'Leave blank to keep current password' : 'Minimum 6 characters'}
              {...register('password')}
              error={errors.password?.message}
            />
            <Select
              label="Role"
              options={ROLES}
              {...register('roleName')}
              error={errors.roleName?.message}
            />
            <Select
              label="Email verified"
              options={[
                { value: 'true', label: 'Verified' },
                { value: 'false', label: 'Not verified' },
              ]}
              {...register('emailVerified')}
              error={errors.emailVerified?.message}
            />
            <Select
              label="Account status"
              options={[
                { value: 'true', label: 'Active' },
                { value: 'false', label: 'Inactive' },
              ]}
              {...register('active')}
              error={errors.active?.message}
            />
          </div>
          <div className="flex justify-end gap-3 border-t border-slate-100 pt-4">
            <Button variant="secondary" type="button" onClick={() => setModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              {editing ? 'Save changes' : 'Create user'}
            </Button>
          </div>
        </form>
      </Modal>

      <SectionPanel
        title="User Directory"
        description="All registered accounts in the system"
        action={
          <span className="rounded-md border border-slate-200 bg-slate-50 px-2 py-1 font-mono text-[11px] font-bold text-slate-600">
            {users.length} users
          </span>
        }
      >
        <DataTable minWidth="900px" className="rounded-none border-0 shadow-none">
          <DataTableHead>
            <DataTableHeadCell>User ID</DataTableHeadCell>
            <DataTableHeadCell>Name</DataTableHeadCell>
            <DataTableHeadCell>Email</DataTableHeadCell>
            <DataTableHeadCell align="center">Role</DataTableHeadCell>
            <DataTableHeadCell align="center">Verified</DataTableHeadCell>
            <DataTableHeadCell align="center">Status</DataTableHeadCell>
            <DataTableHeadCell align="right">Actions</DataTableHeadCell>
          </DataTableHead>
          <DataTableBody>
            {users.map((user) => (
              <DataTableRow key={user.id}>
                <DataTableCell mono>USR-{user.id.toString().padStart(4, '0')}</DataTableCell>
                <DataTableCell className="font-bold text-slate-900">
                  {user.firstName} {user.lastName}
                </DataTableCell>
                <DataTableCell className="text-slate-500">{user.email}</DataTableCell>
                <DataTableCell align="center">
                  <StatusBadge label={user.roleName} tone="info" />
                </DataTableCell>
                <DataTableCell align="center">
                  <StatusBadge
                    label={user.emailVerified ? 'Verified' : 'Pending'}
                    tone={user.emailVerified ? 'success' : 'warning'}
                  />
                </DataTableCell>
                <DataTableCell align="center">
                  <StatusBadge
                    label={user.active ? 'Active' : 'Inactive'}
                    tone={user.active ? 'success' : 'danger'}
                  />
                </DataTableCell>
                <DataTableCell align="right">
                  <div className="flex justify-end gap-1">
                    <button
                      type="button"
                      title="Edit user"
                      onClick={() => openEdit(user)}
                      className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-slate-200 text-slate-600 hover:bg-slate-50"
                    >
                      <Pencil className="h-4 w-4" />
                    </button>
                    <button
                      type="button"
                      title={user.active ? 'Deactivate' : 'Activate'}
                      onClick={() => void toggleActive(user)}
                      className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-slate-200 text-slate-600 hover:bg-slate-50"
                    >
                      {user.active ? <UserX className="h-4 w-4" /> : <UserCheck className="h-4 w-4" />}
                    </button>
                    {currentUser?.id !== user.id && (
                      <button
                        type="button"
                        title="Delete user"
                        onClick={() => void handleDelete(user)}
                        className="inline-flex h-10 w-10 items-center justify-center rounded-xl border border-rose-100 text-rose-600 hover:bg-rose-50"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    )}
                  </div>
                </DataTableCell>
              </DataTableRow>
            ))}
            {users.length === 0 && <DataTableEmpty message="No users found." colSpan={7} />}
          </DataTableBody>
        </DataTable>
      </SectionPanel>
    </div>
  );
};

export default Users;
