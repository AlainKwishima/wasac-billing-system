export const routeMeta: Record<
  string,
  { title: string; description: string }
> = {
  '/dashboard': {
    title: 'System Overview',
    description: 'Real-time metrics and compliance status',
  },
  '/users': {
    title: 'Users Management',
    description: 'Accounts, roles, and directory access',
  },
  '/departments': {
    title: 'Departments',
    description: 'Organizational units and categories',
  },
  '/resources': {
    title: 'Resources Inventory',
    description: 'Books, equipment, and institutional assets',
  },
  '/transactions': {
    title: 'Transactions Log',
    description: 'Borrowing, enrollment, and operations',
  },
  '/profile': {
    title: 'Profile settings',
    description: 'Account details and password',
  },
};

export function getRouteMeta(pathname: string) {
  return routeMeta[pathname] ?? { title: 'IMS Control', description: '' };
}
