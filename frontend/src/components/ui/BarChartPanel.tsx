import React from 'react';
import { cn } from '@/lib/cn';

type BarChartPanelProps = {
  title: string;
  description?: string;
  data: Record<string, number>;
  colors?: Record<string, string>;
  emptyMessage?: string;
};

export const BarChartPanel = ({
  title,
  description,
  data,
  colors = {},
  emptyMessage = 'No data available yet.',
}: BarChartPanelProps) => {
  const entries = Object.entries(data).filter(([, v]) => v >= 0);
  const max = Math.max(...entries.map(([, v]) => v), 1);
  const total = entries.reduce((sum, [, v]) => sum + v, 0);

  return (
    <div className="rounded-2xl border border-slate-200 bg-white shadow-sm">
      <div className="border-b border-slate-100 px-5 py-4 sm:px-6">
        <h3 className="font-display text-sm font-bold text-slate-900">{title}</h3>
        {description && <p className="mt-1 text-xs text-slate-500">{description}</p>}
      </div>
      <div className="space-y-4 px-5 py-5 sm:px-6 sm:py-6">
        {entries.map(([label, count]) => (
          <div key={label} className="space-y-2">
            <div className="flex items-center justify-between gap-4 text-sm">
              <span className="font-medium text-slate-700">{label.replace(/_/g, ' ')}</span>
              <span className="font-mono font-bold tabular-nums text-slate-900">{count}</span>
            </div>
            <div className="h-2.5 overflow-hidden rounded-full bg-slate-100">
              <div
                className={cn('h-full rounded-full transition-all duration-500', colors[label] ?? 'bg-blue-600')}
                style={{ width: `${(count / max) * 100}%` }}
              />
            </div>
          </div>
        ))}
        {entries.length === 0 && (
          <p className="text-sm font-medium text-slate-500">{emptyMessage}</p>
        )}
        {total > 0 && (
          <p className="border-t border-slate-100 pt-3 text-xs text-slate-500">
            Total records: <span className="font-mono font-bold text-slate-700">{total}</span>
          </p>
        )}
      </div>
    </div>
  );
};
