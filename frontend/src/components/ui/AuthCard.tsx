import React from 'react';
import { cn } from '@/lib/cn';
import { BrandLogo } from './BrandLogo';

interface AuthCardProps {
  title: string;
  subtitle: string;
  children: React.ReactNode;
  footer?: React.ReactNode;
  className?: string;
}

export const AuthCard = ({ title, subtitle, children, footer, className }: AuthCardProps) => (
  <div className={cn('auth-card', className)}>
    <div className="mb-8 flex flex-col items-center">
      <BrandLogo size="md" />
      <h1 className="mt-6 font-display text-2xl font-bold tracking-tight text-slate-900">
        {title}
      </h1>
      <p className="mt-2 max-w-xs text-center text-sm leading-relaxed text-slate-500">
        {subtitle}
      </p>
    </div>
    {children}
    {footer && <div className="mt-8 border-t border-slate-100 pt-6">{footer}</div>}
  </div>
);
