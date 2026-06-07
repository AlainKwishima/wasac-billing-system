import React, { useEffect, useState } from 'react';
import { getDepartments, createDepartment } from '@/api/services';
import { Department } from '@/types';
import { Plus } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/Button';
import { Input } from '@/components/Input';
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
  Alert,
} from '@/components/ui';
import { departmentSchema, type DepartmentForm } from '@/lib/validation/schemas';
import { useFormApiErrors } from '@/hooks/useFormApiErrors';
import { usePageError } from '@/hooks/usePageError';
import { useAuth } from '@/context/useAuth';
import { canManageInventory } from '@/lib/roles';

const Departments = () => {
  const { user } = useAuth();
  const canManage = canManageInventory(user?.roleName);
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const { formError, clearFormError, handleApiError } = useFormApiErrors<DepartmentForm>();
  const { pageError, handlePageError, clearPageError } = usePageError();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<DepartmentForm>({
    resolver: zodResolver(departmentSchema),
    defaultValues: { name: '', description: '' },
  });

  const fetchDepartments = async () => {
    try {
      const res = await getDepartments();
      if (res.success) {
        setDepartments(res.data);
      }
    } catch (error) {
      handlePageError(error, 'Failed to load departments');
    }
  };

  useEffect(() => {
    const loadDepartments = async () => {
      try {
        clearPageError();
        const res = await getDepartments();
        if (res.success) {
          setDepartments(res.data);
        }
      } catch (error) {
        handlePageError(error, 'Failed to load departments');
      } finally {
        setLoading(false);
      }
    };
    void loadDepartments();
  }, []);

  const openModal = () => {
    clearFormError();
    reset({ name: '', description: '' });
    setModalOpen(true);
  };

  const onSubmit = async (data: DepartmentForm) => {
    try {
      clearFormError();
      await createDepartment(data);
      reset();
      setModalOpen(false);
      await fetchDepartments();
    } catch (error) {
      handleApiError(error, setError, 'Failed to create department');
    }
  };

  if (loading) {
    return <LoadingState label="Loading departments…" />;
  }

  return (
    <div className="page-stack">
      {pageError && <Alert variant="error">{pageError}</Alert>}
      <PageHeader
        title="Departments"
        description="Manage organizational units and categories."
        action={
          canManage ? (
            <Button size="sm" onClick={openModal}>
              <Plus className="h-4 w-4" aria-hidden />
              New Department
            </Button>
          ) : undefined
        }
      />

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Create Department"
        description="Add a new organizational unit to the system."
      >
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
          {formError && <Alert variant="error">{formError}</Alert>}
          <div className="grid grid-cols-1 gap-4">
            <Input
              label="Department Name"
              placeholder="e.g. Information Technology"
              {...register('name')}
              error={errors.name?.message}
            />
            <Input
              label="Description"
              placeholder="Brief description of this unit"
              {...register('description')}
              error={errors.description?.message}
            />
          </div>
          <div className="flex flex-col-reverse gap-3 border-t border-slate-100 pt-4 sm:flex-row sm:justify-end">
            <Button variant="secondary" type="button" onClick={() => setModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              Save Department
            </Button>
          </div>
        </form>
      </Modal>

      <SectionPanel
        title="Department Registry"
        description="All organizational units in the institution"
        action={
          <span className="rounded-md border border-slate-200 bg-slate-50 px-2 py-1 font-mono text-[11px] font-bold text-slate-600">
            {departments.length} records
          </span>
        }
      >
        <DataTable className="rounded-none border-0 shadow-none">
          <DataTableHead>
            <DataTableHeadCell>Dept ID</DataTableHeadCell>
            <DataTableHeadCell>Name</DataTableHeadCell>
            <DataTableHeadCell>Description</DataTableHeadCell>
          </DataTableHead>
          <DataTableBody>
            {departments.map((dept) => (
              <DataTableRow key={dept.id}>
                <DataTableCell mono>
                  DEP-{dept.id.toString().padStart(3, '0')}
                </DataTableCell>
                <DataTableCell className="font-bold text-blue-600">{dept.name}</DataTableCell>
                <DataTableCell className="text-slate-500">{dept.description}</DataTableCell>
              </DataTableRow>
            ))}
            {departments.length === 0 && (
              <DataTableEmpty message="No departments found." colSpan={3} />
            )}
          </DataTableBody>
        </DataTable>
      </SectionPanel>
    </div>
  );
};

export default Departments;
