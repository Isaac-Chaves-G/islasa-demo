import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { ThemeProvider, CssBaseline } from '@mui/material'
import { PersistGate } from 'redux-persist/integration/react'
import { theme } from '@/theme/theme'
import { persistor } from '@/store'
import { PrivateRoute } from '@/components/auth/PrivateRoute'
import { RoleWrapper } from '@/components/auth/RoleWrapper'
import { AppLayout } from '@/components/layout/AppLayout'
import { LoginPage } from '@/pages/LoginPage'
import { RegisterPage } from '@/pages/RegisterPage'
import { DashboardPage } from '@/pages/DashboardPage'
import { UsuariosPage } from '@/pages/UsuariosPage'
import { RolesPage } from '@/pages/RolesPage'
import { PermisosPage } from '@/pages/PermisosPage'
import { EjerciciosPage } from '@/pages/EjerciciosPage'
import { RutinasPage } from '@/pages/RutinasPage'
import { ProgresoPage } from '@/pages/ProgresoPage'
import { EventosPage } from '@/pages/EventosPage'
import { EntrenadorPage } from '@/pages/EntrenadorPage'
import { AdminPanelPage } from '@/pages/AdminPanelPage'
import { RecomendacionesPage } from '@/pages/RecomendacionesPage'
import { UnauthorizedPage } from '@/pages/UnauthorizedPage'
import { NotFoundPage } from '@/pages/NotFoundPage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'

export default function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <PersistGate loading={<LoadingSpinner fullPage />} persistor={persistor}>
        <BrowserRouter basename="/spa">
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route element={<PrivateRoute />}>
              <Route element={<AppLayout />}>
                <Route index element={<DashboardPage />} />
                <Route path="ejercicios" element={<EjerciciosPage />} />
                <Route path="rutinas" element={<RutinasPage />} />
                <Route element={<RoleWrapper allowedRoles={['USUARIO']} />}>
                  <Route path="progreso" element={<ProgresoPage />} />
                  <Route path="mensajes" element={<RecomendacionesPage />} />
                </Route>
                <Route path="eventos" element={<EventosPage />} />
                <Route element={<RoleWrapper allowedRoles={['ADMIN', 'ENTRENADOR']} />}>
                  <Route path="entrenador" element={<EntrenadorPage />} />
                </Route>
                <Route element={<RoleWrapper allowedRoles={['ADMIN', 'ENTRENADOR']} />}>
                  <Route path="usuarios" element={<UsuariosPage />} />
                </Route>
                <Route element={<RoleWrapper allowedRoles={['ADMIN']} />}>
                  <Route path="admin" element={<AdminPanelPage />} />
                  <Route path="roles" element={<RolesPage />} />
                  <Route path="permisos" element={<PermisosPage />} />
                </Route>
                <Route path="unauthorized" element={<UnauthorizedPage />} />
              </Route>
            </Route>
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </BrowserRouter>
      </PersistGate>
    </ThemeProvider>
  )
}
