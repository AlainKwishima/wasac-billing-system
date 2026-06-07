import React, { InputHTMLAttributes } from 'react';
import type { LucideIcon } from 'lucide-react';
import { cn } from '@/lib/cn';

interface TextFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  error?: string;
  hint?: string;
  icon?: LucideIcon;
}

export const TextField = React.forwardRef<HTMLInputElement, TextFieldProps>(
  ({ label, error, hint, icon: Icon, className, id, ...props }, ref) => {
    const fieldId = id || props.name;

    return (
      <div className="w-full">
        <label htmlFor={fieldId} className="field-label">
          {label}
        </label>
        <div className="field-input-wrap">
          {Icon && <Icon className="field-icon" aria-hidden />}
          <input
            ref={ref}
            id={fieldId}
            aria-invalid={error ? true : undefined}
            aria-describedby={
              error ? `${fieldId}-error` : hint ? `${fieldId}-hint` : undefined
            }
            className={cn(
              'field-input',
              Icon && 'pl-11',
              error && 'field-input--error',
              className
            )}
            {...props}
          />
        </div>
        {error && (
          <p id={`${fieldId}-error`} role="alert" className="mt-2 text-xs font-medium text-rose-600">
            {error}
          </p>
        )}
        {!error && hint && (
          <p id={`${fieldId}-hint`} className="mt-2 text-xs text-slate-500">
            {hint}
          </p>
        )}
      </div>
    );
  }
);
TextField.displayName = 'TextField';
