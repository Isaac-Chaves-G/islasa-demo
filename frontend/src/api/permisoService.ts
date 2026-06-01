import api from './axiosClient'
import type { Permission, PermissionRequest } from '@/types'

export const permisoService = {
  getAll: () => api.get<Permission[]>('/api/permisos'),

  getById: (id: number) => api.get<Permission>(`/api/permisos/${id}`),

  create: (data: PermissionRequest) =>
    api.post<Permission>('/api/permisos', data),

  update: (id: number, data: PermissionRequest) =>
    api.put<Permission>(`/api/permisos/${id}`, data),

  remove: (id: number) => api.delete(`/api/permisos/${id}`),
}
