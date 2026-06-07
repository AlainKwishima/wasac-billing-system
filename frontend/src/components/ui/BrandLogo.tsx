import { Building2 } from 'lucide-react';
import { cn } from '@/lib/cn';

interface BrandLogoProps {
  size?: 'sm' | 'md' | 'lg';
  showText?: boolean;
  className?: string;
}

const sizes = {
  sm: { box: 'h-9 w-9', icon: 'h-4 w-4', text: 'text-base' },
  md: { box: 'h-11 w-11', icon: 'h-5 w-5', text: 'text-lg' },
  lg: { box: 'h-14 w-14', icon: 'h-7 w-7', text: 'text-xl' },
};

export const BrandLogo = ({ size = 'md', showText = true, className }: BrandLogoProps) => {
  const s = sizes[size];
  return (
    <div className={cn('flex flex-col items-center gap-3 text-center', className)}>
      <div
        className={cn(
          'flex items-center justify-center rounded-2xl bg-gradient-to-br from-blue-600 to-blue-700 text-white shadow-lg shadow-blue-600/25',
          s.box
        )}
        aria-hidden
      >
        <Building2 className={s.icon} />
      </div>
      {showText && (
        <div>
          <p className={cn('font-display font-bold tracking-tight text-slate-900', s.text)}>
            IMS Control
          </p>
          <p className="mt-0.5 text-xs font-medium text-slate-500">
            Institution Management System
          </p>
        </div>
      )}
    </div>
  );
};
