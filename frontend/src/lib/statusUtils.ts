import {
  ShieldCheck,
  ShieldAlert,
  AlertTriangle,
  type LucideIcon,
} from 'lucide-react';

export type StatusTone = 'success' | 'warning' | 'danger' | 'info' | 'neutral';

export function resourceStatusTone(
  status: string
): { tone: StatusTone; label: string; icon?: LucideIcon } {
  if (status === 'AVAILABLE') {
    return { tone: 'success', label: 'Available', icon: ShieldCheck };
  }
  if (status === 'MAINTENANCE') {
    return { tone: 'warning', label: 'Maintenance', icon: AlertTriangle };
  }
  return { tone: 'danger', label: status, icon: ShieldAlert };
}

export function transactionStatusTone(status: string): StatusTone {
  switch (status) {
    case 'PENDING':
      return 'warning';
    case 'ACTIVE':
      return 'info';
    case 'COMPLETED':
      return 'success';
    case 'CANCELLED':
      return 'neutral';
    default:
      return 'neutral';
  }
}

export function formatStatusLabel(status: string): string {
  return status.charAt(0) + status.slice(1).toLowerCase();
}
