import { createSlice, type PayloadAction } from '@reduxjs/toolkit'
import type { AuthState, LoginResponse, UserRole } from '@/types'
import { parseLoginResponse } from '@/utils/auth'

const initialState: AuthState = {
  token: null,
  email: null,
  role: null,
  permissions: [],
  isAuthenticated: false,
}

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setCredentials: (state, action: PayloadAction<LoginResponse>) => {
      const { role, permissions } = parseLoginResponse(action.payload)
      state.token = action.payload.token
      state.email = action.payload.email
      state.role = role
      state.permissions = permissions
      state.isAuthenticated = true
    },
    logout: () => initialState,
    setRole: (state, action: PayloadAction<UserRole | null>) => {
      state.role = action.payload
    },
  },
})

export const { setCredentials, logout, setRole } = authSlice.actions
export default authSlice.reducer
