import { BookOpen, Repeat, Clock, CheckCircle2 } from 'lucide-react';
import { DashboardSummary } from '@/types';
import { StatsCard, BarChartPanel } from '@/components/ui';
import { formatStatusLabel } from '@/lib/statusUtils';

const statusBarColors: Record<string, string> = {
  PENDING: 'bg-amber-500',
  ACTIVE: 'bg-blue-600',
  COMPLETED: 'bg-emerald-600',
  CANCELLED: 'bg-slate-400',
};

type Props = {
  data: DashboardSummary;
};

export const UserDashboardView = ({ data }: Props) => {
  const myStatus = Object.fromEntries(
    Object.entries(data.myTransactionsByStatus ?? {}).map(([k, v]) => [formatStatusLabel(k), v])
  );

  return (
    <div className="space-y-6">
      <div className="metric-grid">
        <StatsCard
          title="My transactions"
          value={data.myTransactions}
          icon={Repeat}
          accent="blue"
          badge="Your activity"
        />
        <StatsCard
          title="Available resources"
          value={data.availableResources}
          icon={BookOpen}
          accent="emerald"
          badge="Can request"
        />
        <StatsCard
          title="Pending"
          value={data.myTransactionsByStatus?.PENDING ?? 0}
          icon={Clock}
          accent="amber"
          badge="Awaiting approval"
        />
        <StatsCard
          title="Completed"
          value={data.myTransactionsByStatus?.COMPLETED ?? 0}
          icon={CheckCircle2}
          accent="emerald"
          badge="Finished"
        />
      </div>

      <BarChartPanel
        title="My transaction status"
        description="Your personal borrowing and request history"
        data={myStatus}
        colors={statusBarColors}
        emptyMessage="You have not created any transactions yet."
      />
    </div>
  );
};
