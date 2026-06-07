import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '@/context/useAuth';
import type { AppRole } from '@/lib/roles';

type RoleRouteProps = {
  children: React.ReactNode;
  allowedRoles: AppRole[];
};

export const RoleRoute = ({ children, allowedRoles }: RoleRouteProps) => {
  const { isAuthenticated, user } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  const role = (user?.roleName ?? '').toUpperCase() as AppRole;
  if (!allowedRoles.includes(role)) {
    return <Navigate to="/dashboard" replace />;
  }

  return <>{children}</>;
};
