import React from 'react';
import { Outlet, Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '@/context/useAuth';

const PUBLIC_WHEN_AUTH = ['/reset-password', '/forgot-password'];

const AuthLayout = () => {
  const { isAuthenticated } = useAuth();
  const location = useLocation();

  if (isAuthenticated && !PUBLIC_WHEN_AUTH.some((p) => location.pathname.startsWith(p))) {
    return <Navigate to="/dashboard" replace />;
  }

  return (
    <div className="auth-canvas auth-grid-pattern flex min-h-screen items-center justify-center px-4 py-10 sm:px-6">
      <div className="relative z-10 w-full max-w-[30rem]">
        <Outlet />
      </div>
    </div>
  );
};

export default AuthLayout;
