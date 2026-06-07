import React from 'react';
import { Bell, AlertTriangle, ShieldCheck, ShieldX, type LucideIcon } from 'lucide-react';
import { cn } from '@/lib/cn';
import type { StatusTone } from '@/lib/statusUtils';

interface StatusBadgeProps {
  label: string;
  tone?: StatusTone;
  icon?: LucideIcon;
  className?: string;
}

const toneStyles: Record<StatusTone, string> = {
  success: 'bg-emerald-50 text-emerald-700 ring-1 ring-emerald-200/80',
  warning: 'bg-amber-50 text-amber-800 ring-1 ring-amber-200/80',
  danger: 'bg-rose-50 text-rose-700 ring-1 ring-rose-200/80',
  info: 'bg-blue-50 text-blue-700 ring-1 ring-blue-200/80',
  neutral: 'bg-slate-100 text-slate-700 ring-1 ring-slate-200',
};

const defaultIcons: Partial<Record<StatusTone, LucideIcon>> = {
  success: ShieldCheck,
  warning: AlertTriangle,
  danger: ShieldX,
  info: Bell,
};

export const StatusBadge = ({
  label,
  tone = 'neutral',
  icon,
  className,
}: StatusBadgeProps) => {
  const Icon = icon ?? defaultIcons[tone];
  return (
    <span
      className={cn(
        'inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-semibold',
        toneStyles[tone],
        className
      )}
    >
      {Icon && <Icon className="h-3.5 w-3.5" aria-hidden />}
      {label}
    </span>
  );
};
