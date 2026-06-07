import { Users, BookOpen, Repeat, Building2, ShieldCheck, AlertTriangle } from 'lucide-react';
import { DashboardSummary } from '@/types';
import { StatsCard, Tabs, BarChartPanel } from '@/components/ui';
import { formatStatusLabel } from '@/lib/statusUtils';

const statusBarColors: Record<string, string> = {
  PENDING: 'bg-amber-500',
  ACTIVE: 'bg-blue-600',
  COMPLETED: 'bg-emerald-600',
  CANCELLED: 'bg-slate-400',
  AVAILABLE: 'bg-emerald-600',
  UNAVAILABLE: 'bg-rose-500',
  MAINTENANCE: 'bg-amber-500',
};

type Props = {
  data: DashboardSummary;
  activeTab: string;
  onTabChange: (id: string) => void;
};

const tabs = [
  { id: 'overview', label: 'Overview' },
  { id: 'transactions', label: 'Transactions' },
  { id: 'resources', label: 'Resources' },
];

export const AdminDashboardView = ({ data, activeTab, onTabChange }: Props) => {
  const txStatus = Object.fromEntries(
    Object.entries(data.transactionsByStatus).map(([k, v]) => [formatStatusLabel(k), v])
  );

  return (
    <>
      <Tabs tabs={tabs} activeId={activeTab} onChange={onTabChange} ariaLabel="Admin dashboard views" />

      {activeTab === 'overview' && (
        <div className="metric-grid">
          <StatsCard title="Users" value={data.totalUsers} icon={Users} accent="blue" badge="Directory" />
          <StatsCard title="Departments" value={data.totalDepartments} icon={Building2} accent="slate" badge="Units" />
          <StatsCard title="Resources" value={data.totalResources} icon={BookOpen} accent="slate" badge="Inventory" />
          <StatsCard title="Transactions" value={data.totalTransactions} icon={Repeat} accent="blue" badge="All records" />
          <StatsCard
            title="Active"
            value={data.transactionsByStatus?.ACTIVE ?? 0}
            icon={ShieldCheck}
            accent="emerald"
            badge="In progress"
          />
          <StatsCard
            title="Pending"
            value={data.transactionsByStatus?.PENDING ?? 0}
            icon={AlertTriangle}
            accent="amber"
            badge="Needs action"
          />
        </div>
      )}

      {activeTab === 'transactions' && (
        <BarChartPanel
          title="Transaction status distribution"
          description="Live counts from the transactions table"
          data={txStatus}
          colors={statusBarColors}
        />
      )}

      {activeTab === 'resources' && (
        <BarChartPanel
          title="Resource availability"
          description="Current inventory status breakdown"
          data={data.resourcesByStatus ?? {}}
          colors={statusBarColors}
        />
      )}
    </>
  );
};
