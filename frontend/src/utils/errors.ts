import axios from 'axios'
import type { ApiError } from '@/types'

export function getErrorMessage(error: unknown, fallback: string): string {
  if (axios.isAxiosError<ApiError>(error)) {
    const data = error.response?.data
    if (data?.message) {
      return data.message
    }
    if (data?.fieldErrors) {
      return Object.values(data.fieldErrors).join(', ')
    }
    if (error.response?.status === 403) {
      return 'No tienes permisos para realizar esta acción.'
    }
    if (error.response?.status === 401) {
      return 'Sesión expirada. Inicia sesión nuevamente.'
    }
  }
  return fallback
}
