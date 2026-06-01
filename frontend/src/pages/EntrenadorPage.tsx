import { useCallback, useEffect, useState } from 'react'
import {
  Box,
  Button,
  Card,
  CardContent,
  Grid,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import SendIcon from '@mui/icons-material/Send'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import type { Progreso, Recomendacion, UsuarioAsignado } from '@/types'
import { getErrorMessage } from '@/utils/errors'

export function EntrenadorPage() {
  const [usuarios, setUsuarios] = useState<UsuarioAsignado[]>([])
  const [progreso, setProgreso] = useState<Progreso[]>([])
  const [recomendaciones, setRecomendaciones] = useState<Recomendacion[]>([])
  const [selectedUser, setSelectedUser] = useState(0)
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadAssigned = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const response = await fitnessService.asignados()
      setUsuarios(response.data)
      setSelectedUser((current) => current || response.data[0]?.idUsuario || 0)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar usuarios asignados.'))
    } finally {
      setLoading(false)
    }
  }, [])

  const loadUserData = useCallback(async (idUsuario: number) => {
    if (!idUsuario) {
      return
    }
    try {
      const [progresoRes, recomendacionesRes] = await Promise.all([
        fitnessService.progreso(idUsuario),
        fitnessService.recomendaciones(idUsuario),
      ])
      setProgreso(progresoRes.data)
      setRecomendaciones(recomendacionesRes.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar seguimiento del usuario.'))
    }
  }, [])

  useEffect(() => {
    void loadAssigned()
  }, [loadAssigned])

  useEffect(() => {
    void loadUserData(selectedUser)
  }, [loadUserData, selectedUser])

  const sendRecommendation = async () => {
    if (!selectedUser || !message.trim()) {
      return
    }
    try {
      await fitnessService.recomendar(selectedUser, message.trim())
      setMessage('')
      await loadUserData(selectedUser)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al enviar recomendacion.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  const currentUser = usuarios.find((usuario) => usuario.idUsuario === selectedUser)

  return (
    <>
      <PageHeader
        title="Entrenador"
        subtitle="Seguimiento de usuarios asignados, avances y recomendaciones instantaneas"
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <Grid container spacing={3}>
        <Grid item xs={12} md={4}>
          <Card>
            <CardContent>
              <Stack spacing={2}>
                <Typography variant="h6">Usuario asignado</Typography>
                <TextField
                  select
                  label="Usuario"
                  value={selectedUser}
                  onChange={(e) => setSelectedUser(Number(e.target.value))}
                  fullWidth
                >
                  {usuarios.map((usuario) => (
                    <MenuItem key={usuario.idUsuario} value={usuario.idUsuario}>
                      {usuario.nombre} {usuario.apellido}
                    </MenuItem>
                  ))}
                </TextField>
                {currentUser && (
                  <Typography variant="body2" color="text.secondary">
                    {currentUser.email}
                  </Typography>
                )}
                <TextField
                  label="Recomendacion o alerta"
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  multiline
                  minRows={4}
                  fullWidth
                />
                <Button
                  variant="contained"
                  startIcon={<SendIcon />}
                  onClick={() => void sendRecommendation()}
                >
                  Enviar
                </Button>
              </Stack>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={8}>
          <Grid container spacing={2}>
            <Grid item xs={12} md={6}>
              <Card sx={{ height: '100%' }}>
                <CardContent>
                  <Typography variant="h6" mb={2}>
                    Progreso reciente
                  </Typography>
                  <Stack spacing={1}>
                    {progreso.map((item) => (
                      <Box key={item.idRegistro} sx={{ borderBottom: '1px solid', borderColor: 'divider', pb: 1 }}>
                        <Typography fontWeight={700}>{item.rutinaNombre}</Typography>
                        <Typography variant="body2" color="text.secondary">
                          {item.fecha} · {item.minutosCompletados} min · esfuerzo {item.nivelEsfuerzo}/10
                        </Typography>
                      </Box>
                    ))}
                  </Stack>
                </CardContent>
              </Card>
            </Grid>
            <Grid item xs={12} md={6}>
              <Card sx={{ height: '100%' }}>
                <CardContent>
                  <Typography variant="h6" mb={2}>
                    Recomendaciones enviadas
                  </Typography>
                  <Stack spacing={1}>
                    {recomendaciones.map((item) => (
                      <Box
                        key={item.idRecomendacion}
                        sx={{ borderBottom: '1px solid', borderColor: 'divider', pb: 1 }}
                      >
                        <Typography variant="body2">{item.contenido}</Typography>
                        <Typography variant="caption" color="text.secondary">
                          {new Date(item.fechaHora).toLocaleString('es-CO')}
                        </Typography>
                      </Box>
                    ))}
                  </Stack>
                </CardContent>
              </Card>
            </Grid>
          </Grid>
        </Grid>
      </Grid>
    </>
  )
}
