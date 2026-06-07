import React from 'react';
import { AlertCircle, CheckCircle2, Info } from 'lucide-react';
import { cn } from '@/lib/cn';

type AlertVariant = 'error' | 'success' | 'info';

interface AlertProps {
  variant?: AlertVariant;
  children: React.ReactNode;
  className?: string;
}

const styles: Record<AlertVariant, string> = {
  error: 'border-rose-200/80 bg-rose-50 text-rose-800',
  success: 'border-emerald-200/80 bg-emerald-50 text-emerald-800',
  info: 'border-blue-200/80 bg-blue-50 text-blue-800',
};

const icons: Record<AlertVariant, React.ElementType> = {
  error: AlertCircle,
  success: CheckCircle2,
  info: Info,
};

export const Alert = ({ variant = 'error', children, className }: AlertProps) => {
  const Icon = icons[variant];
  return (
    <div
      role="alert"
      className={cn(
        'flex items-start gap-3 rounded-xl border px-4 py-3 text-sm',
        styles[variant],
        className
      )}
    >
      <Icon className="mt-0.5 h-4 w-4 shrink-0 opacity-80" aria-hidden />
      <div className="leading-relaxed">{children}</div>
    </div>
  );
};
