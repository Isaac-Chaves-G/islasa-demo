import { useCallback, useEffect, useState } from 'react'
import {
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  Grid,
  List,
  ListItem,
  ListItemText,
  Stack,
  Typography,
} from '@mui/material'
import NotificationsActiveIcon from '@mui/icons-material/NotificationsActive'
import { ActivityFeed } from '@/components/activity/ActivityFeed'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import { useWebSocket } from '@/hooks/useWebSocket'
import type { Notificacion, Recomendacion } from '@/types'
import { getErrorMessage } from '@/utils/errors'

export function RecomendacionesPage() {
  const { messages, connected } = useWebSocket(true)
  const [recomendaciones, setRecomendaciones] = useState<Recomendacion[]>([])
  const [notificaciones, setNotificaciones] = useState<Notificacion[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setError(null)
    try {
      const [recomendacionesResponse, notificacionesResponse] = await Promise.all([
        fitnessService.recomendaciones(),
        fitnessService.notificaciones(),
      ])
      setRecomendaciones(recomendacionesResponse.data)
      setNotificaciones(notificacionesResponse.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar recomendaciones.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  useEffect(() => {
    const newest = messages[0]
    if (newest && ['RECOMENDACION', 'EVENTO', 'RUTINA', 'ASIGNACION'].includes(newest.type)) {
      void loadData()
    }
  }, [loadData, messages])

  const markAsRead = async (id: number) => {
    try {
      const response = await fitnessService.marcarNotificacionLeida(id)
      setNotificaciones((items) =>
        items.map((item) => (item.idNotificacion === id ? response.data : item)),
      )
    } catch (err) {
      setError(getErrorMessage(err, 'Error al actualizar notificacion.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Mensajes"
        subtitle="Recomendaciones y alertas enviadas por tu entrenador"
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <Grid container spacing={3}>
        <Grid item xs={12} md={7}>
          <Stack spacing={2}>
            {recomendaciones.map((item) => (
              <Card key={item.idRecomendacion}>
                <CardContent>
                  <Stack direction="row" spacing={2} alignItems="flex-start">
                    <NotificationsActiveIcon color="primary" />
                    <Box>
                      <Typography fontWeight={700}>{item.entrenadorNombre}</Typography>
                      <Typography variant="body2" color="text.secondary" mb={1}>
                        {new Date(item.fechaHora).toLocaleString('es-CO')}
                      </Typography>
                      <Typography>{item.contenido}</Typography>
                    </Box>
                  </Stack>
                </CardContent>
              </Card>
            ))}
            {recomendaciones.length === 0 && (
              <Card>
                <CardContent>
                  <Typography color="text.secondary">
                    Todavia no tienes recomendaciones registradas.
                  </Typography>
                </CardContent>
              </Card>
            )}
          </Stack>
        </Grid>
        <Grid item xs={12} md={5}>
          <Stack spacing={2}>
            <Card>
              <CardContent>
                <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
                  <Typography variant="h6">Notificaciones guardadas</Typography>
                  <Chip
                    label={`${notificaciones.filter((item) => !item.leida).length} nuevas`}
                    color="primary"
                    size="small"
                  />
                </Stack>
                {notificaciones.length === 0 ? (
                  <Typography color="text.secondary" variant="body2">
                    No hay notificaciones guardadas.
                  </Typography>
                ) : (
                  <List dense disablePadding>
                    {notificaciones.slice(0, 8).map((item) => (
                      <ListItem
                        key={item.idNotificacion}
                        divider
                        secondaryAction={
                          !item.leida ? (
                            <Button size="small" onClick={() => void markAsRead(item.idNotificacion)}>
                              Marcar leida
                            </Button>
                          ) : null
                        }
                      >
                        <ListItemText
                          primary={item.mensaje}
                          secondary={`${item.tipo} - ${new Date(item.fechaHora).toLocaleString('es-CO')}`}
                          primaryTypographyProps={{ fontWeight: item.leida ? 400 : 700, pr: 8 }}
                        />
                      </ListItem>
                    ))}
                  </List>
                )}
              </CardContent>
            </Card>
            <ActivityFeed messages={messages} connected={connected} />
          </Stack>
        </Grid>
      </Grid>
    </>
  )
}
