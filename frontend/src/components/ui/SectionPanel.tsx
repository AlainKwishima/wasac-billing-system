import React from 'react';
import { cn } from '@/lib/cn';

interface SectionPanelProps {
  title: string;
  description?: string;
  action?: React.ReactNode;
  children: React.ReactNode;
  className?: string;
}

export const SectionPanel = ({
  title,
  description,
  action,
  children,
  className,
}: SectionPanelProps) => (
  <section className={cn('app-card', className)}>
    <div className="flex flex-col gap-3 border-b border-slate-100 px-5 py-4 sm:flex-row sm:items-center sm:justify-between sm:px-6 sm:py-5">
      <div>
        <h2 className="font-display text-base font-bold text-slate-900">{title}</h2>
        {description && <p className="mt-1 text-sm text-slate-500">{description}</p>}
      </div>
      {action}
    </div>
    <div>{children}</div>
  </section>
);
