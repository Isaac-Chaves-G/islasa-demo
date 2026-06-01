import api from './axiosClient'
import type { Usuario, UsuarioRequest } from '@/types'

export const usuarioService = {
  getAll: () => api.get<Usuario[]>('/api/usuarios'),

  getById: (id: number) => api.get<Usuario>(`/api/usuarios/${id}`),

  create: (data: UsuarioRequest) => api.post<Usuario>('/api/usuarios', data),

  update: (id: number, data: UsuarioRequest) =>
    api.put<Usuario>(`/api/usuarios/${id}`, data),

  remove: (id: number) => api.delete(`/api/usuarios/${id}`),
}
