import { BookOpen, Repeat, Building2, ShieldCheck, AlertTriangle } from 'lucide-react';
import { DashboardSummary } from '@/types';
import { StatsCard, Tabs, BarChartPanel } from '@/components/ui';
import { formatStatusLabel } from '@/lib/statusUtils';

const statusBarColors: Record<string, string> = {
  PENDING: 'bg-amber-500',
  ACTIVE: 'bg-blue-600',
  COMPLETED: 'bg-emerald-600',
  CANCELLED: 'bg-slate-400',
};

type Props = {
  data: DashboardSummary;
  activeTab: string;
  onTabChange: (id: string) => void;
};

const tabs = [
  { id: 'overview', label: 'Operations' },
  { id: 'transactions', label: 'Transactions' },
];

export const StaffDashboardView = ({ data, activeTab, onTabChange }: Props) => {
  const txStatus = Object.fromEntries(
    Object.entries(data.transactionsByStatus).map(([k, v]) => [formatStatusLabel(k), v])
  );

  return (
    <>
      <Tabs tabs={tabs} activeId={activeTab} onChange={onTabChange} ariaLabel="Staff dashboard views" />

      {activeTab === 'overview' && (
        <div className="metric-grid">
          <StatsCard title="Departments" value={data.totalDepartments} icon={Building2} accent="slate" badge="Organizational" />
          <StatsCard title="Resources" value={data.totalResources} icon={BookOpen} accent="blue" badge="Inventory" />
          <StatsCard title="Transactions" value={data.totalTransactions} icon={Repeat} accent="blue" badge="Workflows" />
          <StatsCard
            title="Available assets"
            value={data.availableResources}
            icon={BookOpen}
            accent="emerald"
            badge="Ready to issue"
          />
          <StatsCard
            title="Pending"
            value={data.transactionsByStatus?.PENDING ?? 0}
            icon={AlertTriangle}
            accent="amber"
            badge="Awaiting action"
          />
          <StatsCard
            title="Active"
            value={data.transactionsByStatus?.ACTIVE ?? 0}
            icon={ShieldCheck}
            accent="emerald"
            badge="In progress"
          />
        </div>
      )}

      {activeTab === 'transactions' && (
        <BarChartPanel
          title="Transaction pipeline"
          description="Real-time status counts across all users"
          data={txStatus}
          colors={statusBarColors}
        />
      )}
    </>
  );
};
