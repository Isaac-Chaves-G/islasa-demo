import { useState } from 'react'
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
import { Link, useNavigate } from 'react-router-dom'
import { authService } from '@/api/authService'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { getErrorMessage } from '@/utils/errors'

export function RegisterPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({
    nombre: '',
    apellido: '',
    email: '',
    password: '',
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)

  const handleChange = (field: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }))
  }

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault()
    setLoading(true)
    setError(null)
    setSuccess(null)
    try {
      await authService.register({
        ...form,
        roleId: 3,
      })
      setSuccess('Cuenta creada. Ahora puedes iniciar sesión.')
      setTimeout(() => {
        void navigate('/login')
      }, 1500)
    } catch (err) {
      setError(getErrorMessage(err, 'No fue posible registrar el usuario.'))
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
      bgcolor="background.default"
      p={2}
    >
      <Card sx={{ width: '100%', maxWidth: 480 }}>
        <CardContent sx={{ p: 4 }}>
          <Typography variant="h5" fontWeight={700} mb={2}>
            Crear cuenta
          </Typography>
          <AlertMessage message={error} onClose={() => setError(null)} />
          <AlertMessage
            severity="success"
            message={success}
            onClose={() => setSuccess(null)}
          />
          <Box component="form" onSubmit={(e) => void handleSubmit(e)}>
            <Stack spacing={2}>
              <TextField label="Nombre" value={form.nombre} onChange={handleChange('nombre')} required fullWidth />
              <TextField label="Apellido" value={form.apellido} onChange={handleChange('apellido')} required fullWidth />
              <TextField label="Email" type="email" value={form.email} onChange={handleChange('email')} required fullWidth />
              <TextField label="Contraseña" type="password" value={form.password} onChange={handleChange('password')} required fullWidth />
              <Button type="submit" variant="contained" disabled={loading}>
                {loading ? 'Registrando...' : 'Registrarse'}
              </Button>
            </Stack>
          </Box>
          <Typography variant="body2" mt={2}>
            <MuiLink component={Link} to="/login">
              Volver al inicio de sesión
            </MuiLink>
          </Typography>
        </CardContent>
      </Card>
    </Box>
  )
}
