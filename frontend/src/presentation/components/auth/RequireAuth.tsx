import { Navigate, useLocation } from 'react-router-dom';
import { isAuthenticated } from '@infrastructure/auth/session';
import type { ReactNode } from 'react';

export function RequireAuth({ children }: { children: ReactNode }) {
  const location = useLocation();
  if (!isAuthenticated()) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  return children;
}
