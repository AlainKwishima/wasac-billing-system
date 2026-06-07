import React, { useEffect, useState } from 'react';
import {
  getTransactions,
  createTransaction,
  updateTransactionStatus,
  getResources,
  getUsers,
} from '@/api/services';
import { Transaction, Resource, User } from '@/types';
import { Plus, Play, CheckCircle2, XCircle } from 'lucide-react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/Button';
import { Select } from '@/components/Select';
import {
  PageHeader,
  LoadingState,
  Modal,
  Alert,
  SectionPanel,
  DataTable,
  DataTableHead,
  DataTableHeadCell,
  DataTableBody,
  DataTableRow,
  DataTableCell,
  DataTableEmpty,
  StatusBadge,
  formatStatusLabel,
  transactionStatusTone,
  IconButton,
} from '@/components/ui';
import { transactionSchema, type TransactionForm } from '@/lib/validation/schemas';
import { useFormApiErrors } from '@/hooks/useFormApiErrors';
import { usePageError } from '@/hooks/usePageError';
import { useAuth } from '@/context/useAuth';
import { canUpdateTransactionStatus } from '@/lib/roles';

const Transactions = () => {
  const { user } = useAuth();
  const isEndUser = user?.roleName === 'USER';
  const canManageStatus = canUpdateTransactionStatus(user?.roleName);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [resources, setResources] = useState<Resource[]>([]);
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const { formError, clearFormError, handleApiError } = useFormApiErrors<TransactionForm>();
  const { pageError, handlePageError, clearPageError } = usePageError();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<TransactionForm>({
    resolver: zodResolver(transactionSchema),
    defaultValues: { userId: '', resourceId: '' },
  });

  const fetchData = async () => {
    const [txData, resData] = await Promise.all([getTransactions(), getResources()]);
    if (txData.success) setTransactions(txData.data);
    if (resData.success) setResources(resData.data);
    if (!isEndUser) {
      const usrData = await getUsers();
      if (usrData.success) setUsers(usrData.data);
    }
  };

  useEffect(() => {
    const loadData = async () => {
      try {
        clearPageError();
        await fetchData();
      } catch (error) {
        handlePageError(error, 'Failed to load transactions');
      } finally {
        setLoading(false);
      }
    };
    void loadData();
  }, [isEndUser]);

  const openModal = () => {
    clearFormError();
    reset({
      userId: isEndUser && user ? String(user.id) : '',
      resourceId: '',
    });
    setModalOpen(true);
  };

  const onSubmit = async (data: TransactionForm) => {
    try {
      clearFormError();
      const userId = isEndUser && user ? user.id : parseInt(data.userId ?? '', 10);
      if (!userId || Number.isNaN(userId)) {
        setError('userId', { type: 'manual', message: 'User is required' });
        return;
      }
      await createTransaction({
        userId,
        resourceId: parseInt(data.resourceId, 10),
      });
      reset();
      setModalOpen(false);
      await fetchData();
    } catch (error) {
      handleApiError(error, setError, 'Failed to create transaction');
    }
  };

  const handleStatusUpdate = async (id: number, status: string) => {
    try {
      await updateTransactionStatus(id, status);
      await fetchData();
    } catch (error) {
      handlePageError(error, 'Failed to update transaction status');
    }
  };

  if (loading) {
    return <LoadingState label="Loading transactions…" />;
  }

  return (
    <div className="page-stack">
      {pageError && <Alert variant="error">{pageError}</Alert>}
      <PageHeader
        title={isEndUser ? 'My transactions' : 'Transactions Log'}
        description={
          isEndUser
            ? 'Request available resources and track your activity.'
            : 'Manage borrowing, enrollment, and operational workflows.'
        }
        action={
          <Button size="sm" onClick={openModal}>
            <Plus className="h-4 w-4" aria-hidden />
            {isEndUser ? 'Request resource' : 'New Transaction'}
          </Button>
        }
      />

      <Modal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        title={isEndUser ? 'Request a resource' : 'Issue Transaction'}
        description={
          isEndUser
            ? 'Select an available resource to start a request.'
            : 'Assign a resource to a user and start a new workflow.'
        }
      >
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
          {formError && <Alert variant="error">{formError}</Alert>}
          <div className="grid grid-cols-1 gap-4">
            {!isEndUser && (
              <Select
                label="User"
                placeholder="Select a user"
                {...register('userId')}
                error={errors.userId?.message}
                options={users.map((u) => ({
                  value: u.id,
                  label: `${u.firstName} ${u.lastName} (${u.email})`,
                }))}
              />
            )}
            <Select
              label="Resource"
              placeholder="Select a resource"
              {...register('resourceId')}
              error={errors.resourceId?.message}
              options={resources
                .filter((r) => r.status === 'AVAILABLE')
                .map((r) => ({
                  value: r.id,
                  label: `${r.code} - ${r.name}`,
                }))}
            />
          </div>
          <div className="flex flex-col-reverse gap-3 border-t border-slate-100 pt-4 sm:flex-row sm:justify-end">
            <Button variant="secondary" type="button" onClick={() => setModalOpen(false)}>
              Cancel
            </Button>
            <Button type="submit" isLoading={isSubmitting}>
              {isEndUser ? 'Submit request' : 'Issue Transaction'}
            </Button>
          </div>
        </form>
      </Modal>

      <SectionPanel
        title="Operations Ledger"
        description="Active and historical transaction records"
        action={
          <span className="rounded-md border border-slate-200 bg-slate-50 px-2 py-1 font-mono text-[11px] font-bold text-slate-600">
            {transactions.length} entries
          </span>
        }
      >
        <DataTable minWidth="900px" className="rounded-none border-0 shadow-none">
          <DataTableHead>
            <DataTableHeadCell>TXN ID</DataTableHeadCell>
            <DataTableHeadCell>Resource</DataTableHeadCell>
            {!isEndUser && <DataTableHeadCell>User</DataTableHeadCell>}
            <DataTableHeadCell>Date</DataTableHeadCell>
            <DataTableHeadCell align="center">Status</DataTableHeadCell>
            <DataTableHeadCell align="right">Actions</DataTableHeadCell>
          </DataTableHead>
          <DataTableBody>
            {transactions.map((tx) => (
              <DataTableRow key={tx.id}>
                <DataTableCell mono>
                  TXN-{tx.id.toString().padStart(5, '0')}
                </DataTableCell>
                <DataTableCell className="font-bold text-blue-600">
                  {tx.resource?.code}
                </DataTableCell>
                {!isEndUser && (
                  <DataTableCell className="text-slate-600">{tx.user?.email}</DataTableCell>
                )}
                <DataTableCell className="font-mono text-[11px] font-bold text-slate-500 sm:text-xs">
                  {new Date(tx.transactionDate).toLocaleDateString()}
                </DataTableCell>
                <DataTableCell align="center">
                  <StatusBadge
                    label={formatStatusLabel(tx.status)}
                    tone={transactionStatusTone(tx.status)}
                  />
                </DataTableCell>
                <DataTableCell align="right">
                  {canManageStatus && tx.status === 'PENDING' && (
                    <div className="flex justify-end gap-2">
                      <IconButton
                        icon={Play}
                        label="Activate transaction"
                        tone="blue"
                        onClick={() => handleStatusUpdate(tx.id, 'ACTIVE')}
                      />
                      <IconButton
                        icon={XCircle}
                        label="Cancel transaction"
                        tone="rose"
                        onClick={() => handleStatusUpdate(tx.id, 'CANCELLED')}
                      />
                    </div>
                  )}
                  {canManageStatus && tx.status === 'ACTIVE' && (
                    <div className="flex justify-end">
                      <IconButton
                        icon={CheckCircle2}
                        label="Complete transaction"
                        tone="emerald"
                        onClick={() => handleStatusUpdate(tx.id, 'COMPLETED')}
                      />
                    </div>
                  )}
                </DataTableCell>
              </DataTableRow>
            ))}
            {transactions.length === 0 && (
              <DataTableEmpty message="No transactions found." colSpan={isEndUser ? 5 : 6} />
            )}
          </DataTableBody>
        </DataTable>
      </SectionPanel>
    </div>
  );
};

export default Transactions;
