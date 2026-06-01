import api from './axiosClient'
import type { Role, RoleRequest } from '@/types'

export const roleService = {
  getAll: () => api.get<Role[]>('/api/roles'),

  getById: (id: number) => api.get<Role>(`/api/roles/${id}`),

  create: (data: RoleRequest) => api.post<Role>('/api/roles', data),

  update: (id: number, data: RoleRequest) =>
    api.put<Role>(`/api/roles/${id}`, data),

  remove: (id: number) => api.delete(`/api/roles/${id}`),
}
