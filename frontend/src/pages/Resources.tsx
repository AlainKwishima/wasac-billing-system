import React, { useEffect, useState } from 'react';
import { getResources, createResource, getDepartments } from '@/api/services';
import { Resource, Department } from '@/types';
import { Plus } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/Button';
import { Input } from '@/components/Input';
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
  resourceStatusTone,
  Alert,
} from '@/components/ui';
import { resourceSchema, type ResourceForm } from '@/lib/validation/schemas';
import { useFormApiErrors } from '@/hooks/useFormApiErrors';
import { usePageError } from '@/hooks/usePageError';
import { useAuth } from '@/context/useAuth';
import { canManageInventory } from '@/lib/roles';

const Resources = () => {
  const { user } = useAuth();
  const canManage = canManageInventory(user?.roleName);
  const [resources, setResources] = useState<Resource[]>([]);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const { formError, clearFormError, handleApiError } = useFormApiErrors<ResourceForm>();
  const { pageError, handlePageError, clearPageError } = usePageError();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<ResourceForm>({
    resolver: zodResolver(resourceSchema),
    defaultValues: {
      name: '',
      code: '',
      description: '',
      departmentId: '',
      status: 'AVAILABLE',
    },
  });

  const fetchData = async () => {
    try {
      const [resData, deptData] = await Promise.all([getResources(), getDepartments()]);
      if (resData.success) setResources(resData.data);
      if (deptData.success) setDepartments(deptData.data);
    } catch (error) {
      handlePageError(error, 'Failed to load resources');
    }
  };

  useEffect(() => {
    const loadData = async () => {
      try {
        clearPageError();
        const [resData, deptData] = await Promise.all([getResources(), getDepartments()]);
        if (resData.success) setResources(resData.data);
        if (deptData.success) setDepartments(deptData.data);
      } catch (error) {
        handlePageError(error, 'Failed to load resources');
      } finally {
        setLoading(false);
      }
    };
    void loadData();
  }, []);

  const openModal = () => {
    clearFormError();
    reset({
      name: '',
      code: '',
      description: '',
      departmentId: '',
      status: 'AVAILABLE',
    });
    setModalOpen(true);
  };

  const onSubmit = async (data: ResourceForm) => {
    try {
      clearFormError();
      await createResource({
        name: data.name,
        code: data.code,
        description: data.description,
        status: data.status,
        departmentId: parseInt(data.departmentId, 10),
      });
      reset();
      setModalOpen(false);
      await fetchData();
    } catch (error) {
      handleApiError(error, setError, 'Failed to create resource');
    }
  };

  if (loading) {
    return <LoadingState label="Loading resources…" />;
  }

  return (
    <div className="page-stack">
      {pageError && <Alert variant="error">{pageError}</Alert>}
      <PageHeader
        title="Resources Inventory"
        description="Manage books, equipment, and institutional assets."
        action={
          canManage ? (
            <Button size="sm" onClick={openModal}>
              <Plus className="h-4 w-4" aria-hidden />
              New Resource
            </Button>
          ) : undefined
        }
      />

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Create Resource"
        description="Register a new asset in the inventory."
        className="sm:max-w-xl"
      >
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
          {formError && <Alert variant="error">{formError}</Alert>}
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Input label="Resource Name" {...register('name')} error={errors.name?.message} />
            <Input
              label="Code"
              placeholder="e.g. BOK-101"
              hint="Uppercase letters, numbers, hyphens, underscores"
              {...register('code')}
              error={errors.code?.message}
            />
            <Input
              label="Description"
              className="sm:col-span-2"
              {...register('description')}
              error={errors.description?.message}
            />
            <Select
              label="Department"
              {...register('departmentId')}
              error={errors.departmentId?.message}
              options={departments.map((d) => ({ value: d.id, label: d.name }))}
            />
            <Select
              label="Status"
              {...register('status')}
              error={errors.status?.message}
              placeholder="Select status"
              options={[
                { value: 'AVAILABLE', label: 'Available' },
                { value: 'UNAVAILABLE', label: 'Unavailable' },
                { value: 'MAINTENANCE', label: 'Maintenance' },
              ]}
            />
          </div>
          <div className="flex flex-col-reverse gap-3 border-t border-slate-100 pt-4 sm:flex-row sm:justify-end">
            <Button variant="secondary" type="button" onClick={() => setModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Save Resource
            </Button>
          </div>
        </form>
      </Modal>

      <SectionPanel
        title="Asset Registry"
        description="Compliance-tracked resources across departments"
        action={
          <span className="rounded-md border border-slate-200 bg-slate-50 px-2 py-1 font-mono text-[11px] font-bold text-slate-600">
            {resources.length} assets
          </span>
        }
      >
        <DataTable minWidth="800px" className="rounded-none border-0 shadow-none">
          <DataTableHead>
            <DataTableHeadCell>Code</DataTableHeadCell>
            <DataTableHeadCell>Name</DataTableHeadCell>
            <DataTableHeadCell>Department</DataTableHeadCell>
            <DataTableHeadCell align="center">Status</DataTableHeadCell>
          </DataTableHead>
          <DataTableBody>
            {resources.map((resource) => {
              const status = resourceStatusTone(resource.status);
              return (
                <DataTableRow key={resource.id}>
                  <DataTableCell mono>{resource.code}</DataTableCell>
                  <DataTableCell className="font-bold text-blue-600">
                    {resource.name}
                  </DataTableCell>
                  <DataTableCell className="text-slate-500">
                    {resource.department?.name}
                  </DataTableCell>
                  <DataTableCell align="center">
                    <StatusBadge
                      label={status.label}
                      tone={status.tone}
                      icon={status.icon}
                    />
                  </DataTableCell>
                </DataTableRow>
              );
            })}
            {resources.length === 0 && (
              <DataTableEmpty message="No resources found." colSpan={4} />
            )}
          </DataTableBody>
        </DataTable>
      </SectionPanel>
    </div>
  );
};

export default Resources;
