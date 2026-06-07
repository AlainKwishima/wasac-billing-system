import React from 'react';
import { cn } from '@/lib/cn';

export interface TabItem {
  id: string;
  label: string;
}

interface TabsProps {
  tabs: TabItem[];
  activeId: string;
  onChange: (id: string) => void;
  className?: string;
  ariaLabel?: string;
}

export const Tabs = ({
  tabs,
  activeId,
  onChange,
  className,
  ariaLabel = 'Section tabs',
}: TabsProps) => (
  <div className={cn('border-b border-slate-200/80', className)}>
    <nav className="-mb-px flex gap-1 overflow-x-auto sm:gap-6" aria-label={ariaLabel}>
      {tabs.map((tab) => {
        const active = tab.id === activeId;
        return (
          <button
            key={tab.id}
            type="button"
            role="tab"
            aria-selected={active}
            onClick={() => onChange(tab.id)}
            className={cn(
              'min-h-11 shrink-0 border-b-2 px-2 pb-3 text-xs font-semibold uppercase tracking-wide transition-colors sm:px-0',
              active
                ? 'border-blue-600 text-blue-600'
                : 'border-transparent text-slate-500 hover:border-slate-300 hover:text-slate-800'
            )}
          >
            {tab.label}
          </button>
        );
      })}
    </nav>
  </div>
);
