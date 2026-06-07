import React from 'react';
import type { LucideIcon } from 'lucide-react';
import { cn } from '@/lib/cn';

export type StatsAccent = 'blue' | 'slate' | 'emerald' | 'amber' | 'rose';

interface StatsCardProps {
  title: string;
  value: number | string;
  badge: string;
  icon: LucideIcon;
  accent?: StatsAccent;
}

const accentMap: Record<
  StatsAccent,
  { value: string; icon: string; badge: string; bar: string }
> = {
  blue: {
    value: 'text-blue-600',
    icon: 'bg-blue-50 text-blue-600 ring-1 ring-blue-100',
    badge: 'bg-blue-50 text-blue-700 ring-1 ring-blue-100',
    bar: 'bg-blue-600',
  },
  slate: {
    value: 'text-slate-900',
    icon: 'bg-slate-100 text-slate-600 ring-1 ring-slate-200',
    badge: 'bg-slate-100 text-slate-700 ring-1 ring-slate-200',
    bar: 'bg-slate-400',
  },
  emerald: {
    value: 'text-emerald-700',
    icon: 'bg-emerald-50 text-emerald-600 ring-1 ring-emerald-100',
    badge: 'bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100',
    bar: 'bg-emerald-500',
  },
  amber: {
    value: 'text-amber-700',
    icon: 'bg-amber-50 text-amber-600 ring-1 ring-amber-100',
    badge: 'bg-amber-50 text-amber-700 ring-1 ring-amber-100',
    bar: 'bg-amber-500',
  },
  rose: {
    value: 'text-rose-700',
    icon: 'bg-rose-50 text-rose-600 ring-1 ring-rose-100',
    badge: 'bg-rose-50 text-rose-700 ring-1 ring-rose-100',
    bar: 'bg-rose-500',
  },
};

export const StatsCard = ({
  title,
  value,
  badge,
  icon: Icon,
  accent = 'blue',
}: StatsCardProps) => {
  const s = accentMap[accent];

  return (
    <div
      className={cn(
        'app-card relative flex h-[8.5rem] flex-col justify-between p-5 transition-all duration-200 hover:-translate-y-0.5'
      )}
    >
      <div className={cn('absolute bottom-0 left-0 top-0 w-1 rounded-l-2xl', s.bar)} />
      <div className="flex items-start justify-between pl-2">
        <div>
          <p className="text-[11px] font-semibold uppercase tracking-wider text-slate-500">
            {title}
          </p>
          <p className={cn('mt-1.5 font-display text-2xl font-bold tabular-nums', s.value)}>
            {value}
          </p>
        </div>
        <div className={cn('flex h-9 w-9 items-center justify-center rounded-xl', s.icon)}>
          <Icon className="h-4 w-4" aria-hidden />
        </div>
      </div>
      <span className={cn('ml-2 self-start rounded-md px-2 py-0.5 text-[10px] font-semibold', s.badge)}>
        {badge}
      </span>
    </div>
  );
};
