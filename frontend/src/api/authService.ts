import api from './axiosClient'
import type { LoginRequest, LoginResponse, Usuario, UsuarioRequest } from '@/types'

export const authService = {
  login: (data: LoginRequest) =>
    api.post<LoginResponse>('/api/auth/login', data),

  register: (data: UsuarioRequest) =>
    api.post<Usuario>('/api/auth/register', data),
}
