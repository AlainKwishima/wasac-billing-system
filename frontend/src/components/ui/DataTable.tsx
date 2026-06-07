import React from 'react';
import { Inbox } from 'lucide-react';
import { cn } from '@/lib/cn';

interface DataTableProps {
  children: React.ReactNode;
  className?: string;
  minWidth?: string;
  caption?: string;
}

export const DataTable = ({
  children,
  className,
  minWidth = '700px',
  caption,
}: DataTableProps) => (
  <div className={cn('w-full overflow-x-auto', className)}>
    <table
      className="w-full border-collapse text-left text-sm"
      style={{ minWidth }}
    >
      {caption && <caption className="sr-only">{caption}</caption>}
      {children}
    </table>
  </div>
);

export const DataTableHead = ({ children }: { children: React.ReactNode }) => (
  <thead>
    <tr className="border-b border-slate-200 bg-slate-50/80">
      {children}
    </tr>
  </thead>
);

export const DataTableHeadCell = ({
  children,
  align = 'left',
  className,
}: {
  children: React.ReactNode;
  align?: 'left' | 'center' | 'right';
  className?: string;
}) => (
  <th
    className={cn(
      'px-4 py-3.5 text-[11px] font-semibold uppercase tracking-wider text-slate-500',
      align === 'center' && 'text-center',
      align === 'right' && 'text-right',
      className
    )}
  >
    {children}
  </th>
);

export const DataTableBody = ({ children }: { children: React.ReactNode }) => (
  <tbody className="divide-y divide-slate-100">{children}</tbody>
);

export const DataTableRow = ({
  children,
  className,
}: {
  children: React.ReactNode;
  className?: string;
}) => (
  <tr className={cn('transition-colors hover:bg-slate-50/60', className)}>{children}</tr>
);

export const DataTableCell = ({
  children,
  align = 'left',
  mono = false,
  className,
}: {
  children: React.ReactNode;
  align?: 'left' | 'center' | 'right';
  mono?: boolean;
  className?: string;
}) => (
  <td
    className={cn(
      'px-4 py-4 text-slate-700',
      align === 'center' && 'text-center',
      align === 'right' && 'text-right',
      mono && 'font-mono text-xs font-semibold text-slate-900',
      className
    )}
  >
    {children}
  </td>
);

export const DataTableEmpty = ({ message, colSpan }: { message: string; colSpan: number }) => (
  <tr>
    <td colSpan={colSpan} className="px-4 py-20 text-center">
      <div className="mx-auto flex max-w-sm flex-col items-center gap-4">
        <div className="flex h-14 w-14 items-center justify-center rounded-2xl border border-slate-200 bg-slate-50 text-slate-400">
          <Inbox className="h-6 w-6" aria-hidden />
        </div>
        <div>
          <p className="text-sm font-semibold text-slate-700">Nothing here yet</p>
          <p className="mt-1 text-sm text-slate-500">{message}</p>
        </div>
      </div>
    </td>
  </tr>
);
