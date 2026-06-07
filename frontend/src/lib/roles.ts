import type { LucideIcon } from 'lucide-react';
import {
  LayoutDashboard,
  Users,
  BookOpen,
  Repeat,
  Building2,
  UserCircle,
} from 'lucide-react';

export type AppRole = 'ADMIN' | 'STAFF' | 'USER';

export type NavItem = {
  name: string;
  href: string;
  icon: LucideIcon;
};

const ALL_NAV: NavItem[] = [
  { name: 'Dashboard', href: '/dashboard', icon: LayoutDashboard },
  { name: 'Users', href: '/users', icon: Users },
  { name: 'Departments', href: '/departments', icon: Building2 },
  { name: 'Resources', href: '/resources', icon: BookOpen },
  { name: 'Transactions', href: '/transactions', icon: Repeat },
  { name: 'Profile', href: '/profile', icon: UserCircle },
];

export function getNavItemsForRole(roleName?: string): NavItem[] {
  const role = (roleName ?? 'USER').toUpperCase() as AppRole;

  if (role === 'ADMIN') {
    return ALL_NAV;
  }

  if (role === 'STAFF') {
    return ALL_NAV.filter((item) => item.href !== '/users');
  }

  return ALL_NAV.filter(
    (item) => !['/users', '/departments'].includes(item.href)
  );
}

export function canManageInventory(roleName?: string): boolean {
  const role = (roleName ?? '').toUpperCase();
  return role === 'ADMIN' || role === 'STAFF';
}

export function canManageUsers(roleName?: string): boolean {
  return (roleName ?? '').toUpperCase() === 'ADMIN';
}

export function canUpdateTransactionStatus(roleName?: string): boolean {
  return canManageInventory(roleName);
}
