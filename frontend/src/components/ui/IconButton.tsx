import React, { ButtonHTMLAttributes } from 'react';
import type { LucideIcon } from 'lucide-react';
import { cn } from '@/lib/cn';

type IconButtonTone = 'blue' | 'emerald' | 'rose' | 'slate';

interface IconButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  icon: LucideIcon;
  label: string;
  tone?: IconButtonTone;
}

const tones: Record<IconButtonTone, string> = {
  blue: 'border-blue-100 bg-blue-50 text-blue-700 hover:bg-blue-600 hover:text-white',
  emerald:
    'border-emerald-100 bg-emerald-50 text-emerald-700 hover:bg-emerald-600 hover:text-white',
  rose: 'border-rose-100 bg-rose-50 text-rose-700 hover:bg-rose-600 hover:text-white',
  slate: 'border-slate-200 bg-slate-50 text-slate-700 hover:bg-slate-700 hover:text-white',
};

export const IconButton = React.forwardRef<HTMLButtonElement, IconButtonProps>(
  ({ icon: Icon, label, tone = 'blue', className, ...props }, ref) => (
    <button
      ref={ref}
      type="button"
      title={label}
      aria-label={label}
      className={cn(
        'inline-flex h-10 w-10 items-center justify-center rounded-xl border font-semibold transition-all duration-200 ease-out focus-visible:ring-4 focus-visible:ring-blue-500/20',
        tones[tone],
        className
      )}
      {...props}
    >
      <Icon className="h-4 w-4" />
    </button>
  )
);
IconButton.displayName = 'IconButton';
