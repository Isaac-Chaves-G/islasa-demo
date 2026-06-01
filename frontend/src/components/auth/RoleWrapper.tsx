import { Navigate, Outlet } from 'react-router-dom'
import type { UserRole } from '@/types'
import { useAppSelector } from '@/hooks/useAppDispatch'
import { hasRole } from '@/utils/auth'

interface RoleWrapperProps {
  allowedRoles: UserRole[]
}

export function RoleWrapper({ allowedRoles }: RoleWrapperProps) {
  const role = useAppSelector((state) => state.auth.role)

  if (!hasRole(role, allowedRoles)) {
    return <Navigate to="/unauthorized" replace />
  }

  return <Outlet />
}
