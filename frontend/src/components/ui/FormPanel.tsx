import React from 'react';
import { X } from 'lucide-react';
import { cn } from '@/lib/cn';

interface FormPanelProps {
  title: string;
  description?: string;
  onClose?: () => void;
  children: React.ReactNode;
  className?: string;
}

export const FormPanel = ({
  title,
  description,
  onClose,
  children,
  className,
}: FormPanelProps) => (
  <section
    className={cn(
      'relative overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm',
      className
    )}
    aria-labelledby="form-panel-title"
  >
    <div className="absolute left-0 right-0 top-0 h-1 bg-blue-600" aria-hidden />
    <div className="absolute bottom-0 left-0 top-0 w-1 bg-blue-600/80" aria-hidden />
    <div className="border-b border-slate-100 px-5 py-4 sm:px-6 sm:py-5">
      <div className="flex items-start justify-between gap-4 pl-2">
        <div>
          <h2
            id="form-panel-title"
            className="font-display text-lg font-bold tracking-tight text-slate-900"
          >
            {title}
          </h2>
          {description && (
            <p className="mt-1 text-sm font-medium text-slate-500">{description}</p>
          )}
        </div>
        {onClose && (
          <button
            type="button"
            onClick={onClose}
            className="inline-flex min-h-[44px] min-w-[44px] items-center justify-center rounded-xl text-slate-400 transition-all duration-200 ease-in-out hover:bg-slate-100 hover:text-slate-700"
            aria-label="Close form"
          >
            <X className="h-5 w-5" />
          </button>
        )}
      </div>
    </div>
    <div className="p-5 sm:p-6">{children}</div>
  </section>
);
