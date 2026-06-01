import { useEffect, useState } from 'react'
import {
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  Typography,
  Link as MuiLink,
  Stack,
} from '@mui/material'
import FitnessCenterIcon from '@mui/icons-material/FitnessCenter'
import { Link, useNavigate } from 'react-router-dom'
import { authService } from '@/api/authService'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { useAppDispatch, useAppSelector } from '@/hooks/useAppDispatch'
import { setCredentials } from '@/store/authSlice'
import { getErrorMessage } from '@/utils/errors'

export function LoginPage() {
  const navigate = useNavigate()
  const dispatch = useAppDispatch()
  const isAuthenticated = useAppSelector((state) => state.auth.isAuthenticated)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (isAuthenticated) {
      void navigate('/', { replace: true })
    }
  }, [isAuthenticated, navigate])

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault()
    setLoading(true)
    setError(null)
    try {
      const { data } = await authService.login({ email, password })
      dispatch(setCredentials(data))
      void navigate('/', { replace: true })
    } catch (err) {
      setError(getErrorMessage(err, 'No fue posible iniciar sesión.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <Box
      minHeight="100vh"
      display="flex"
      alignItems="center"
      justifyContent="center"
      sx={{
        background: 'linear-gradient(135deg, #0d47a1 0%, #00897b 100%)',
        p: 2,
      }}
    >
      <Card sx={{ width: '100%', maxWidth: 420 }}>
        <CardContent sx={{ p: 4 }}>
          <Stack alignItems="center" spacing={1} mb={3}>
            <FitnessCenterIcon color="primary" sx={{ fontSize: 48 }} />
            <Typography variant="h5" fontWeight={700}>
              Fitness Icesi
            </Typography>
            <Typography color="text.secondary" textAlign="center">
              Gestión de actividad física universitaria
            </Typography>
            <Typography variant="caption" color="text.secondary" textAlign="center">
              Usa tu correo institucional. 
            </Typography>
          </Stack>

          <AlertMessage message={error} onClose={() => setError(null)} />

          <Box component="form" onSubmit={(e) => void handleSubmit(e)}>
            <Stack spacing={2}>
              <TextField
                label="Correo institucional"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                fullWidth
              />
              <TextField
                label="Contraseña"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                fullWidth
              />
              <Button type="submit" variant="contained" size="large" disabled={loading}>
                {loading ? 'Ingresando...' : 'Iniciar sesión'}
              </Button>
            </Stack>
          </Box>

          <Typography variant="body2" textAlign="center" mt={3}>
            ¿No tienes cuenta?{' '}
            <MuiLink component={Link} to="/register">
              Regístrate
            </MuiLink>
          </Typography>
        </CardContent>
      </Card>
    </Box>
  )
}
