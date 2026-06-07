import React, { useEffect, useState } from 'react';
import { getDashboardSummary } from '@/api/services';
import { DashboardSummary } from '@/types';
import { PageHeader, LoadingState, Alert } from '@/components/ui';
import { usePageError } from '@/hooks/usePageError';
import { useAuth } from '@/context/useAuth';
import { AdminDashboardView } from '@/components/dashboard/AdminDashboardView';
import { StaffDashboardView } from '@/components/dashboard/StaffDashboardView';
import { UserDashboardView } from '@/components/dashboard/UserDashboardView';

const Dashboard = () => {
  const { user } = useAuth();
  const [data, setData] = useState<DashboardSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('overview');
  const { pageError, handlePageError, clearPageError, setPageError } = usePageError();

  const role = (user?.roleName ?? 'USER').toUpperCase();

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        clearPageError();
        const res = await getDashboardSummary();
        if (res.success) {
          setData(res.data);
        } else {
          setPageError(res.message || 'Failed to load dashboard');
        }
      } catch (error) {
        handlePageError(error, 'Failed to load dashboard');
      } finally {
        setLoading(false);
      }
    };
    void fetchDashboard();
  }, [clearPageError, handlePageError, setPageError]);

  if (loading) {
    return <LoadingState label="Loading dashboard…" />;
  }

  if (!data) {
    return (
      <div className="page-stack">
        <PageHeader title="Dashboard" description="Your institution workspace overview." />
        {pageError && <Alert variant="error">{pageError}</Alert>}
      </div>
    );
  }

  const headerByRole: Record<string, { title: string; description: string }> = {
    ADMIN: {
      title: 'Administration Console',
      description: 'Full system visibility — users, inventory, departments, and transactions.',
    },
    STAFF: {
      title: 'Staff Operations',
      description: 'Manage departments, resources, and transaction workflows.',
    },
    USER: {
      title: 'My Workspace',
      description: 'Track your resource requests and available inventory.',
    },
  };

  const header = headerByRole[role] ?? headerByRole.USER;

  return (
    <div className="page-stack">
      {pageError && <Alert variant="error">{pageError}</Alert>}
      <PageHeader title={header.title} description={header.description} />

      {role === 'ADMIN' && (
        <AdminDashboardView data={data} activeTab={activeTab} onTabChange={setActiveTab} />
      )}
      {role === 'STAFF' && (
        <StaffDashboardView data={data} activeTab={activeTab} onTabChange={setActiveTab} />
      )}
      {role === 'USER' && <UserDashboardView data={data} />}
    </div>
  );
};

export default Dashboard;
