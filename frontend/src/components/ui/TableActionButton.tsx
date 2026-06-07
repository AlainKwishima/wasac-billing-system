import React, { ButtonHTMLAttributes } from 'react';
import { cn } from '@/lib/cn';

interface TableActionButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  children: React.ReactNode;
}

export const TableActionButton = ({
  children,
  className,
  ...props
}: TableActionButtonProps) => (
  <button
    type="button"
    className={cn(
      'inline-flex min-h-[36px] items-center justify-center rounded-xl border border-blue-150 bg-blue-50 px-3 py-1.5 text-xs font-bold text-blue-700',
      'transition-all duration-200 ease-in-out hover:bg-blue-600 hover:text-white',
      'focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:ring-offset-2',
      className
    )}
    {...props}
  >
    {children}
  </button>
);
