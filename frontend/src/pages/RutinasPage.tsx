import { useCallback, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import {
  Box,
  Button,
  Card,
  CardContent,
  Checkbox,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControlLabel,
  Grid,
  IconButton,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import ContentCopyIcon from '@mui/icons-material/ContentCopy'
import DeleteIcon from '@mui/icons-material/Delete'
import EditIcon from '@mui/icons-material/Edit'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import type { Ejercicio, Rutina, RutinaRequest } from '@/types'
import { useAppSelector } from '@/hooks/useAppDispatch'
import { hasRole } from '@/utils/auth'
import { getErrorMessage } from '@/utils/errors'

type PlanItem = {
  series: number
  repeticiones: number
  duracionSegundos: number
  notas: string
}

export function RutinasPage() {
  const role = useAppSelector((state) => state.auth.role)
  const canCreateTemplate = hasRole(role, ['ADMIN', 'ENTRENADOR'])
  const [rutinas, setRutinas] = useState<Rutina[]>([])
  const [plantillas, setPlantillas] = useState<Rutina[]>([])
  const [ejercicios, setEjercicios] = useState<Ejercicio[]>([])
  const [selected, setSelected] = useState<number[]>([])
  const [plan, setPlan] = useState<Record<number, PlanItem>>({})
  const [editing, setEditing] = useState<Rutina | null>(null)
  const [open, setOpen] = useState(false)
  const [form, setForm] = useState({ nombre: '', descripcion: '', esPlantilla: false })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [rutinasRes, plantillasRes, ejerciciosRes] = await Promise.all([
        fitnessService.rutinas(),
        fitnessService.plantillas(),
        fitnessService.ejercicios(),
      ])
      setRutinas(rutinasRes.data)
      setPlantillas(plantillasRes.data)
      setEjercicios(ejerciciosRes.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar rutinas.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const selectedExercises = useMemo(
    () => ejercicios.filter((ejercicio) => selected.includes(ejercicio.idEjercicio)),
    [ejercicios, selected],
  )

  const defaultPlan = (ejercicio: Ejercicio): PlanItem => ({
    series: ejercicio.tipo === 'cardio' ? 1 : 3,
    repeticiones: ejercicio.tipo === 'cardio' ? 1 : 12,
    duracionSegundos: Math.max(60, ejercicio.duracionMinutos * 60),
    notas: '',
  })

  const save = async () => {
    const request: RutinaRequest = {
      nombre: form.nombre,
      descripcion: form.descripcion,
      esPlantilla: form.esPlantilla,
      ejercicios: selectedExercises.map((ejercicio, index) => ({
        idEjercicio: ejercicio.idEjercicio,
        orden: index + 1,
        series: plan[ejercicio.idEjercicio]?.series ?? defaultPlan(ejercicio).series,
        repeticiones:
          plan[ejercicio.idEjercicio]?.repeticiones ?? defaultPlan(ejercicio).repeticiones,
        duracionSegundos:
          plan[ejercicio.idEjercicio]?.duracionSegundos ?? defaultPlan(ejercicio).duracionSegundos,
        notas: plan[ejercicio.idEjercicio]?.notas ?? '',
      })),
    }
    try {
      if (editing) {
        await fitnessService.actualizarRutina(editing.idRutina, request)
      } else {
        await fitnessService.crearRutina(request)
      }
      setOpen(false)
      setEditing(null)
      setForm({ nombre: '', descripcion: '', esPlantilla: false })
      setSelected([])
      setPlan({})
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al guardar rutina.'))
    }
  }

  const openCreate = () => {
    setEditing(null)
    setForm({ nombre: '', descripcion: '', esPlantilla: false })
    setSelected([])
    setPlan({})
    setOpen(true)
  }

  const openEdit = (rutina: Rutina) => {
    setEditing(rutina)
    setForm({
      nombre: rutina.nombre,
      descripcion: rutina.descripcion,
      esPlantilla: rutina.esPlantilla,
    })
    setSelected(rutina.ejercicios.map((item) => item.idEjercicio))
    setPlan(
      rutina.ejercicios.reduce<Record<number, PlanItem>>((acc, item) => {
        acc[item.idEjercicio] = {
          series: item.series ?? 0,
          repeticiones: item.repeticiones ?? 0,
          duracionSegundos: item.duracionSegundos ?? 0,
          notas: item.notas ?? '',
        }
        return acc
      }, {}),
    )
    setOpen(true)
  }

  const toggleExercise = (ejercicio: Ejercicio, checked: boolean) => {
    setSelected((prev) =>
      checked
        ? [...prev, ejercicio.idEjercicio]
        : prev.filter((id) => id !== ejercicio.idEjercicio),
    )
    setPlan((prev) => {
      if (checked) {
        return {
          ...prev,
          [ejercicio.idEjercicio]: prev[ejercicio.idEjercicio] ?? defaultPlan(ejercicio),
        }
      }
      const next = { ...prev }
      delete next[ejercicio.idEjercicio]
      return next
    })
  }

  const updatePlan = (idEjercicio: number, changes: Partial<PlanItem>) => {
    setPlan((prev) => ({
      ...prev,
      [idEjercicio]: {
        ...(prev[idEjercicio] ?? { series: 0, repeticiones: 0, duracionSegundos: 0, notas: '' }),
        ...changes,
      },
    }))
  }

  const remove = async (rutina: Rutina) => {
    if (!window.confirm(`Eliminar la rutina "${rutina.nombre}"?`)) {
      return
    }
    try {
      await fitnessService.eliminarRutina(rutina.idRutina)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar rutina.'))
    }
  }

  const adopt = async (id: number) => {
    try {
      await fitnessService.adoptarPlantilla(id)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al adoptar plantilla.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Rutinas"
        subtitle="Crea rutinas propias, consulta plantillas y adopta planes prediseñados"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
            Nueva rutina
          </Button>
        }
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <Typography variant="h6" mb={2}>
        Mis rutinas y rutinas asignadas
      </Typography>
      <Grid container spacing={2} mb={4}>
        {rutinas.map((rutina) => (
          <Grid item xs={12} md={6} key={rutina.idRutina}>
            <RoutineCard
              rutina={rutina}
              action={
                <Stack direction="row" spacing={0.5}>
                  <IconButton aria-label="editar rutina" onClick={() => openEdit(rutina)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    aria-label="eliminar rutina"
                    color="error"
                    onClick={() => void remove(rutina)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </Stack>
              }
            />
          </Grid>
        ))}
      </Grid>

      <Typography variant="h6" mb={2}>
        Rutinas prediseñadas
      </Typography>
      <Grid container spacing={2}>
        {plantillas.map((rutina) => (
          <Grid item xs={12} md={6} key={rutina.idRutina}>
            <RoutineCard
              rutina={rutina}
              action={
                <Button
                  size="small"
                  startIcon={<ContentCopyIcon />}
                  onClick={() => void adopt(rutina.idRutina)}
                >
                  Adoptar
                </Button>
              }
            />
          </Grid>
        ))}
      </Grid>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="md">
        <DialogTitle>{editing ? 'Editar rutina' : 'Nueva rutina'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} mt={1}>
            <TextField
              label="Nombre"
              value={form.nombre}
              onChange={(e) => setForm((f) => ({ ...f, nombre: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Descripcion"
              value={form.descripcion}
              onChange={(e) => setForm((f) => ({ ...f, descripcion: e.target.value }))}
              multiline
              minRows={2}
              fullWidth
            />
            {canCreateTemplate && (
              <FormControlLabel
                control={
                  <Checkbox
                    checked={form.esPlantilla}
                    onChange={(e) =>
                      setForm((f) => ({ ...f, esPlantilla: e.target.checked }))
                    }
                  />
                }
                label="Publicar como rutina prediseñada"
              />
            )}
            <Typography variant="subtitle2">Ejercicios</Typography>
            <Grid container spacing={1}>
              {ejercicios.map((ejercicio) => (
                <Grid item xs={12} sm={6} key={ejercicio.idEjercicio}>
                  <FormControlLabel
                    control={
                      <Checkbox
                        checked={selected.includes(ejercicio.idEjercicio)}
                        onChange={(e) => toggleExercise(ejercicio, e.target.checked)}
                      />
                    }
                    label={`${ejercicio.nombre} (${ejercicio.tipo})`}
                  />
                </Grid>
              ))}
            </Grid>
            {selectedExercises.length > 0 && (
              <Stack spacing={1.5}>
                <Typography variant="subtitle2">Plan por ejercicio</Typography>
                {selectedExercises.map((ejercicio) => {
                  const item = plan[ejercicio.idEjercicio] ?? defaultPlan(ejercicio)
                  return (
                    <Box
                      key={ejercicio.idEjercicio}
                      sx={{
                        border: '1px solid',
                        borderColor: 'divider',
                        borderRadius: 1,
                        p: 1.5,
                      }}
                    >
                      <Typography variant="body2" fontWeight={700} mb={1}>
                        {ejercicio.nombre}
                      </Typography>
                      <Grid container spacing={1.5}>
                        <Grid item xs={6} sm={3}>
                          <TextField
                            label="Series"
                            type="number"
                            size="small"
                            value={item.series}
                            inputProps={{ min: 0 }}
                            onChange={(e) =>
                              updatePlan(ejercicio.idEjercicio, {
                                series: Number(e.target.value),
                              })
                            }
                            fullWidth
                          />
                        </Grid>
                        <Grid item xs={6} sm={3}>
                          <TextField
                            label="Repeticiones"
                            type="number"
                            size="small"
                            value={item.repeticiones}
                            inputProps={{ min: 0 }}
                            onChange={(e) =>
                              updatePlan(ejercicio.idEjercicio, {
                                repeticiones: Number(e.target.value),
                              })
                            }
                            fullWidth
                          />
                        </Grid>
                        <Grid item xs={12} sm={3}>
                          <TextField
                            label="Duracion (seg)"
                            type="number"
                            size="small"
                            value={item.duracionSegundos}
                            inputProps={{ min: 0 }}
                            onChange={(e) =>
                              updatePlan(ejercicio.idEjercicio, {
                                duracionSegundos: Number(e.target.value),
                              })
                            }
                            fullWidth
                          />
                        </Grid>
                        <Grid item xs={12} sm={3}>
                          <TextField
                            label="Notas"
                            size="small"
                            value={item.notas}
                            onChange={(e) =>
                              updatePlan(ejercicio.idEjercicio, { notas: e.target.value })
                            }
                            fullWidth
                          />
                        </Grid>
                      </Grid>
                    </Box>
                  )
                })}
              </Stack>
            )}
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancelar</Button>
          <Button variant="contained" disabled={!form.nombre || selected.length === 0} onClick={() => void save()}>
            Guardar
          </Button>
        </DialogActions>
      </Dialog>
    </>
  )
}

function RoutineCard({ rutina, action }: { rutina: Rutina; action?: ReactNode }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Stack spacing={1.5}>
          <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
            <Box>
              <Typography variant="h6">{rutina.nombre}</Typography>
              <Typography variant="body2" color="text.secondary">
                {rutina.usuarioNombre}
              </Typography>
            </Box>
            <Stack direction="row" spacing={1}>
              {rutina.esPlantilla && <Chip label="Plantilla" color="primary" size="small" />}
              {action}
            </Stack>
          </Stack>
          <Typography variant="body2">{rutina.descripcion}</Typography>
          <Stack spacing={0.5}>
            {rutina.ejercicios.map((item) => (
              <Typography variant="body2" color="text.secondary" key={item.idRutinaEjercicio}>
                {item.orden}. {item.ejercicioNombre} · {item.series ?? 0}x
                {item.repeticiones ?? 0} · {Math.round((item.duracionSegundos ?? 0) / 60)} min
              </Typography>
            ))}
          </Stack>
        </Stack>
      </CardContent>
    </Card>
  )
}
