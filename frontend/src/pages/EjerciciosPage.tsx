import { useCallback, useEffect, useState } from 'react'
import {
  Button,
  Card,
  CardContent,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Grid,
  IconButton,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import DeleteIcon from '@mui/icons-material/Delete'
import EditIcon from '@mui/icons-material/Edit'
import PlayCircleIcon from '@mui/icons-material/PlayCircle'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import type { Ejercicio, EjercicioRequest } from '@/types'
import { getErrorMessage } from '@/utils/errors'

const emptyForm: EjercicioRequest = {
  nombre: '',
  tipo: 'fuerza',
  descripcion: '',
  duracionMinutos: 10,
  dificultad: 'basico',
  urlVideo: '',
  esPredefinido: false,
}

export function EjerciciosPage() {
  const [ejercicios, setEjercicios] = useState<Ejercicio[]>([])
  const [form, setForm] = useState<EjercicioRequest>(emptyForm)
  const [editing, setEditing] = useState<Ejercicio | null>(null)
  const [open, setOpen] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const response = await fitnessService.ejercicios()
      setEjercicios(response.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar ejercicios.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyForm)
    setOpen(true)
  }

  const openEdit = (ejercicio: Ejercicio) => {
    setEditing(ejercicio)
    setForm({
      nombre: ejercicio.nombre,
      tipo: ejercicio.tipo,
      descripcion: ejercicio.descripcion,
      duracionMinutos: ejercicio.duracionMinutos,
      dificultad: ejercicio.dificultad,
      urlVideo: ejercicio.urlVideo ?? '',
      esPredefinido: ejercicio.esPredefinido,
    })
    setOpen(true)
  }

  const save = async () => {
    try {
      if (editing) {
        await fitnessService.actualizarEjercicio(editing.idEjercicio, form)
      } else {
        await fitnessService.crearEjercicio(form)
      }
      setOpen(false)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al guardar ejercicio.'))
    }
  }

  const remove = async (id: number) => {
    if (!window.confirm('Eliminar este ejercicio?')) {
      return
    }
    try {
      await fitnessService.eliminarEjercicio(id)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar ejercicio.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Ejercicios"
        subtitle="Base de datos con tipo, dificultad, duracion y videos demostrativos"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
            Nuevo ejercicio
          </Button>
        }
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <Grid container spacing={2}>
        {ejercicios.map((ejercicio) => (
          <Grid item xs={12} md={6} lg={4} key={ejercicio.idEjercicio}>
            <Card sx={{ height: '100%' }}>
              <CardContent>
                <Stack spacing={1.5}>
                  <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                    <Typography variant="h6">{ejercicio.nombre}</Typography>
                    <Stack direction="row">
                      <IconButton aria-label="editar" onClick={() => openEdit(ejercicio)}>
                        <EditIcon />
                      </IconButton>
                      <IconButton
                        aria-label="eliminar"
                        color="error"
                        onClick={() => void remove(ejercicio.idEjercicio)}
                      >
                        <DeleteIcon />
                      </IconButton>
                    </Stack>
                  </Stack>
                  <Stack direction="row" spacing={1} flexWrap="wrap">
                    <Chip label={ejercicio.tipo} size="small" />
                    <Chip label={ejercicio.dificultad} size="small" color="secondary" />
                    <Chip label={`${ejercicio.duracionMinutos} min`} size="small" />
                  </Stack>
                  <Typography variant="body2" color="text.secondary">
                    {ejercicio.descripcion}
                  </Typography>
                  {ejercicio.urlVideo && (
                    <Button
                      href={ejercicio.urlVideo}
                      target="_blank"
                      rel="noreferrer"
                      startIcon={<PlayCircleIcon />}
                      size="small"
                    >
                      Ver video
                    </Button>
                  )}
                </Stack>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>{editing ? 'Editar ejercicio' : 'Nuevo ejercicio'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} mt={1}>
            <TextField
              label="Nombre"
              value={form.nombre}
              onChange={(e) => setForm((f) => ({ ...f, nombre: e.target.value }))}
              fullWidth
            />
            <TextField
              select
              label="Tipo"
              value={form.tipo}
              onChange={(e) => setForm((f) => ({ ...f, tipo: e.target.value }))}
              fullWidth
            >
              {['fuerza', 'cardio', 'movilidad'].map((tipo) => (
                <MenuItem value={tipo} key={tipo}>
                  {tipo}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label="Descripcion"
              value={form.descripcion}
              onChange={(e) => setForm((f) => ({ ...f, descripcion: e.target.value }))}
              multiline
              minRows={3}
              fullWidth
            />
            <TextField
              label="Duracion en minutos"
              type="number"
              value={form.duracionMinutos}
              onChange={(e) =>
                setForm((f) => ({ ...f, duracionMinutos: Number(e.target.value) }))
              }
              fullWidth
            />
            <TextField
              select
              label="Dificultad"
              value={form.dificultad}
              onChange={(e) => setForm((f) => ({ ...f, dificultad: e.target.value }))}
              fullWidth
            >
              {['basico', 'intermedio', 'avanzado'].map((dificultad) => (
                <MenuItem value={dificultad} key={dificultad}>
                  {dificultad}
                </MenuItem>
              ))}
            </TextField>
            <TextField
              label="URL de video"
              value={form.urlVideo}
              onChange={(e) => setForm((f) => ({ ...f, urlVideo: e.target.value }))}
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
