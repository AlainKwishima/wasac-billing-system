import React from 'react';
import { Loader2 } from 'lucide-react';
import { cn } from '@/lib/cn';

interface LoadingStateProps {
  label?: string;
  className?: string;
}

export const LoadingState = ({
  label = 'Loading…',
  className,
}: LoadingStateProps) => (
  <div
    className={cn(
      'flex min-h-[320px] flex-col items-center justify-center gap-4 rounded-2xl border border-slate-200/80 bg-white',
      className
    )}
    role="status"
    aria-live="polite"
    aria-busy="true"
  >
    <div className="flex h-12 w-12 items-center justify-center rounded-full bg-blue-50">
      <Loader2 className="h-6 w-6 animate-spin text-blue-600" aria-hidden />
    </div>
    <p className="text-sm font-medium text-slate-500">{label}</p>
  </div>
);
