import axios from 'axios'
import type { Store } from '@reduxjs/toolkit'
import type { RootState } from '@/store'
import { logout } from '@/store/authSlice'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? '',
  headers: {
    'Content-Type': 'application/json',
  },
})

let storeRef: Store<RootState> | null = null

export function injectStore(store: Store<RootState>): void {
  storeRef = store
}

api.interceptors.request.use((config) => {
  const token = storeRef?.getState().auth.token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (axios.isAxiosError(error) && error.response?.status === 401) {
      storeRef?.dispatch(logout())
    }
    return Promise.reject(error)
  },
)

export default api
