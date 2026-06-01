import { useCallback, useEffect, useState } from 'react'
import {
  Button,
  Card,
  CardContent,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid,
  IconButton,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import DeleteIcon from '@mui/icons-material/Delete'
import EditIcon from '@mui/icons-material/Edit'
import EventAvailableIcon from '@mui/icons-material/EventAvailable'
import { ActivityFeed } from '@/components/activity/ActivityFeed'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import { useWebSocket } from '@/hooks/useWebSocket'
import { useAppSelector } from '@/hooks/useAppDispatch'
import type { Evento, EventoRequest } from '@/types'
import { hasPermission } from '@/utils/auth'
import { getErrorMessage } from '@/utils/errors'

const emptyForm: EventoRequest = {
  nombre: '',
  descripcion: '',
  lugar: '',
  fechaInicio: new Date().toISOString().slice(0, 16),
  fechaFin: new Date(Date.now() + 60 * 60 * 1000).toISOString().slice(0, 16),
  capacidadMax: 30,
}

export function EventosPage() {
  const permissions = useAppSelector((state) => state.auth.permissions)
  const canWrite = hasPermission(permissions, ['WRITE_EVENTOS', 'MANAGE_ROLES'])
  const { messages, connected } = useWebSocket(true)
  const [eventos, setEventos] = useState<Evento[]>([])
  const [form, setForm] = useState<EventoRequest>(emptyForm)
  const [editing, setEditing] = useState<Evento | null>(null)
  const [open, setOpen] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const response = await fitnessService.eventos()
      setEventos(response.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar eventos.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const save = async () => {
    try {
      if (editing) {
        await fitnessService.actualizarEvento(editing.idEvento, form)
      } else {
        await fitnessService.crearEvento(form)
      }
      setOpen(false)
      setEditing(null)
      setForm(emptyForm)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al guardar evento.'))
    }
  }

  const openCreate = () => {
    setEditing(null)
    setForm(emptyForm)
    setOpen(true)
  }

  const openEdit = (evento: Evento) => {
    setEditing(evento)
    setForm({
      nombre: evento.nombre,
      descripcion: evento.descripcion,
      lugar: evento.lugar,
      fechaInicio: evento.fechaInicio.slice(0, 16),
      fechaFin: evento.fechaFin.slice(0, 16),
      capacidadMax: evento.capacidadMax,
    })
    setOpen(true)
  }

  const remove = async (evento: Evento) => {
    if (!window.confirm(`Eliminar el evento "${evento.nombre}"?`)) {
      return
    }
    try {
      await fitnessService.eliminarEvento(evento.idEvento)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar evento.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Eventos y espacios"
        subtitle="Horarios, clases, torneos y disponibilidad con avisos en tiempo real"
        action={
          canWrite ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
              Nuevo evento
            </Button>
          ) : undefined
        }
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <Grid container spacing={3}>
        <Grid item xs={12} md={7}>
          <Grid container spacing={2}>
            {eventos.map((evento) => (
              <Grid item xs={12} key={evento.idEvento}>
                <Card>
                  <CardContent>
                    <Stack direction="row" spacing={2} alignItems="flex-start">
                      <EventAvailableIcon color="primary" />
                      <Stack spacing={0.75}>
                        <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                          <Typography variant="h6">{evento.nombre}</Typography>
                          {canWrite && (
                            <Stack direction="row" spacing={0.5}>
                              <IconButton aria-label="editar evento" onClick={() => openEdit(evento)}>
                                <EditIcon />
                              </IconButton>
                              <IconButton
                                aria-label="eliminar evento"
                                color="error"
                                onClick={() => void remove(evento)}
                              >
                                <DeleteIcon />
                              </IconButton>
                            </Stack>
                          )}
                        </Stack>
                        <Typography variant="body2" color="text.secondary">
                          {evento.lugar}
                        </Typography>
                        <Typography variant="body2">
                          {formatDate(evento.fechaInicio)} - {formatDate(evento.fechaFin)}
                        </Typography>
                        <Typography variant="body2">{evento.descripcion}</Typography>
                        <Typography variant="body2" color="text.secondary">
                          Capacidad: {evento.capacidadMax}
                        </Typography>
                      </Stack>
                    </Stack>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </Grid>
        <Grid item xs={12} md={5}>
          <ActivityFeed messages={messages} connected={connected} />
        </Grid>
      </Grid>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>{editing ? 'Editar evento o espacio' : 'Nuevo evento o espacio'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} mt={1}>
            <TextField
              label="Nombre"
              value={form.nombre}
              onChange={(e) => setForm((current) => ({ ...current, nombre: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Lugar"
              value={form.lugar}
              onChange={(e) => setForm((current) => ({ ...current, lugar: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Inicio"
              type="datetime-local"
              value={form.fechaInicio}
              onChange={(e) =>
                setForm((current) => ({ ...current, fechaInicio: e.target.value }))
              }
              fullWidth
            />
            <TextField
              label="Fin"
              type="datetime-local"
              value={form.fechaFin}
              onChange={(e) => setForm((current) => ({ ...current, fechaFin: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Capacidad"
              type="number"
              value={form.capacidadMax}
              onChange={(e) =>
                setForm((current) => ({ ...current, capacidadMax: Number(e.target.value) }))
              }
              fullWidth
            />
            <TextField
              label="Descripcion"
              value={form.descripcion}
              onChange={(e) =>
                setForm((current) => ({ ...current, descripcion: e.target.value }))
              }
              multiline
              minRows={3}
              fullWidth
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancelar</Button>
          <Button variant="contained" onClick={() => void save()}>
            Guardar
          </Button>
        </DialogActions>
      </Dialog>
    </>
  )
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat('es-CO', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value))
}
