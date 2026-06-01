import type { LoginResponse, UserRole } from '@/types'

const ROLE_PREFIX = 'ROLE_'

export function extractRoleFromAuthorities(authorities: string[]): UserRole | null {
  const roleAuthority = authorities.find((a) => a.startsWith(ROLE_PREFIX))
  if (!roleAuthority) {
    return null
  }
  return roleAuthority.replace(ROLE_PREFIX, '') as UserRole
}

export function extractPermissions(authorities: string[]): string[] {
  return authorities.filter((a) => !a.startsWith(ROLE_PREFIX))
}

export function parseLoginResponse(response: LoginResponse): {
  role: UserRole | null
  permissions: string[]
} {
  const permissions = extractPermissions(response.roles)
  const role = extractRoleFromAuthorities(response.roles)
  return { role, permissions }
}

export function hasPermission(
  permissions: string[],
  required: string | string[],
): boolean {
  const requiredList = Array.isArray(required) ? required : [required]
  return requiredList.some((p) => permissions.includes(p))
}

export function hasRole(role: UserRole | null, allowed: UserRole[]): boolean {
  if (!role) {
    return false
  }
  return allowed.includes(role)
}
