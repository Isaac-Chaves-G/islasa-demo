import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Box,
  Button,
  Card,
  CardContent,
  Grid,
  MenuItem,
  Stack,
  TextField,
  ToggleButton,
  ToggleButtonGroup,
  Typography,
} from '@mui/material'
import DownloadIcon from '@mui/icons-material/Download'
import SaveIcon from '@mui/icons-material/Save'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import type { Progreso, ProgresoRequest, Rutina, StatsResponse } from '@/types'
import { getErrorMessage } from '@/utils/errors'

interface DetailForm {
  seriesRealizadas: number
  repeticionesRealizadas: number
  duracionRealizadaSeg: number
}

export function ProgresoPage() {
  const [rutinas, setRutinas] = useState<Rutina[]>([])
  const [historial, setHistorial] = useState<Progreso[]>([])
  const [stats, setStats] = useState<StatsResponse | null>(null)
  const [periodo, setPeriodo] = useState<'weekly' | 'monthly'>('weekly')
  const [detalles, setDetalles] = useState<Record<number, DetailForm>>({})
  const [form, setForm] = useState({
    idRutina: 0,
    fecha: new Date().toISOString().slice(0, 10),
    nivelEsfuerzo: 5,
    minutosCompletados: 30,
    notas: '',
  })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [rutinasRes, progresoRes, statsRes] = await Promise.all([
        fitnessService.rutinas(),
        fitnessService.progreso(),
        fitnessService.estadisticas(periodo),
      ])
      setRutinas(rutinasRes.data.filter((rutina) => !rutina.esPlantilla))
      setHistorial(progresoRes.data)
      setStats(statsRes.data)
      setForm((current) => ({
        ...current,
        idRutina: current.idRutina || rutinasRes.data[0]?.idRutina || 0,
      }))
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar progreso.'))
    } finally {
      setLoading(false)
    }
  }, [periodo])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const selectedRoutine = useMemo(
    () => rutinas.find((rutina) => rutina.idRutina === form.idRutina),
    [form.idRutina, rutinas],
  )

  useEffect(() => {
    if (!selectedRoutine) {
      setDetalles({})
      return
    }
    setDetalles((current) => {
      const next: Record<number, DetailForm> = {}
      selectedRoutine.ejercicios.forEach((item) => {
        next[item.idEjercicio] = current[item.idEjercicio] ?? {
          seriesRealizadas: item.series ?? 0,
          repeticionesRealizadas: item.repeticiones ?? 0,
          duracionRealizadaSeg: item.duracionSegundos ?? 0,
        }
      })
      return next
    })
  }, [selectedRoutine])

  const save = async () => {
    if (!selectedRoutine) {
      return
    }
    const request: ProgresoRequest = {
      ...form,
      detalles: selectedRoutine.ejercicios.map((item) => ({
        idEjercicio: item.idEjercicio,
        seriesRealizadas: detalles[item.idEjercicio]?.seriesRealizadas ?? 0,
        repeticionesRealizadas: detalles[item.idEjercicio]?.repeticionesRealizadas ?? 0,
        duracionRealizadaSeg: detalles[item.idEjercicio]?.duracionRealizadaSeg ?? 0,
      })),
    }
    try {
      await fitnessService.registrarProgreso(request)
      setForm((current) => ({ ...current, notas: '' }))
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al registrar progreso.'))
    }
  }

  const downloadPdf = async () => {
    try {
      const response = await fitnessService.descargarReporte()
      const url = URL.createObjectURL(response.data)
      const link = document.createElement('a')
      link.href = url
      link.download = 'reporte-progreso.pdf'
      link.click()
      URL.revokeObjectURL(url)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al descargar reporte.'))
    }
  }

  const updateDetail = (idEjercicio: number, field: keyof DetailForm, value: number) => {
    setDetalles((current) => ({
      ...current,
      [idEjercicio]: {
        ...(current[idEjercicio] ?? {
          seriesRealizadas: 0,
          repeticionesRealizadas: 0,
          duracionRealizadaSeg: 0,
        }),
        [field]: value,
      },
    }))
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Progreso"
        subtitle="Registra sesiones, revisa historial y descarga tu reporte personal"
        action={
          <Button variant="contained" startIcon={<DownloadIcon />} onClick={() => void downloadPdf()}>
            PDF
          </Button>
        }
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <Grid container spacing={3}>
        <Grid item xs={12} md={5}>
          <Card>
            <CardContent>
              <Stack spacing={2}>
                <Typography variant="h6">Registrar avance</Typography>
                <TextField
                  select
                  label="Rutina"
                  value={form.idRutina}
                  onChange={(e) =>
                    setForm((current) => ({ ...current, idRutina: Number(e.target.value) }))
                  }
                  fullWidth
                >
                  {rutinas.map((rutina) => (
                    <MenuItem key={rutina.idRutina} value={rutina.idRutina}>
                      {rutina.nombre}
                    </MenuItem>
                  ))}
                </TextField>
                <TextField
                  label="Fecha"
                  type="date"
                  value={form.fecha}
                  onChange={(e) => setForm((current) => ({ ...current, fecha: e.target.value }))}
                  fullWidth
                />
                <TextField
                  label="Nivel de esfuerzo (1-10)"
                  type="number"
                  value={form.nivelEsfuerzo}
                  onChange={(e) =>
                    setForm((current) => ({
                      ...current,
                      nivelEsfuerzo: Number(e.target.value),
                    }))
                  }
                  fullWidth
                />
                <TextField
                  label="Minutos completados"
                  type="number"
                  value={form.minutosCompletados}
                  onChange={(e) =>
                    setForm((current) => ({
                      ...current,
                      minutosCompletados: Number(e.target.value),
                    }))
                  }
                  fullWidth
                />
                <TextField
                  label="Notas"
                  value={form.notas}
                  onChange={(e) => setForm((current) => ({ ...current, notas: e.target.value }))}
                  multiline
                  minRows={3}
                  fullWidth
                />
                {selectedRoutine && (
                  <Stack spacing={1}>
                    <Typography variant="subtitle2">Detalle por ejercicio</Typography>
                    {selectedRoutine.ejercicios.map((item) => (
                      <Stack
                        key={item.idEjercicio}
                        spacing={1}
                        sx={{ p: 1.5, border: '1px solid', borderColor: 'divider', borderRadius: 1 }}
                      >
                        <Typography fontWeight={700}>{item.ejercicioNombre}</Typography>
                        <Grid container spacing={1}>
                          <Grid item xs={12} sm={4}>
                            <TextField
                              label="Series"
                              type="number"
                              value={detalles[item.idEjercicio]?.seriesRealizadas ?? 0}
                              onChange={(e) =>
                                updateDetail(item.idEjercicio, 'seriesRealizadas', Number(e.target.value))
                              }
                              fullWidth
                            />
                          </Grid>
                          <Grid item xs={12} sm={4}>
                            <TextField
                              label="Repeticiones"
                              type="number"
                              value={detalles[item.idEjercicio]?.repeticionesRealizadas ?? 0}
                              onChange={(e) =>
                                updateDetail(item.idEjercicio, 'repeticionesRealizadas', Number(e.target.value))
                              }
                              fullWidth
                            />
                          </Grid>
                          <Grid item xs={12} sm={4}>
                            <TextField
                              label="Tiempo (seg)"
                              type="number"
                              value={detalles[item.idEjercicio]?.duracionRealizadaSeg ?? 0}
                              onChange={(e) =>
                                updateDetail(item.idEjercicio, 'duracionRealizadaSeg', Number(e.target.value))
                              }
                              fullWidth
                            />
                          </Grid>
                        </Grid>
                      </Stack>
                    ))}
                  </Stack>
                )}
                <Button
                  variant="contained"
                  startIcon={<SaveIcon />}
                  disabled={!selectedRoutine}
                  onClick={() => void save()}
                >
                  Registrar
                </Button>
              </Stack>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={7}>
          <Grid container spacing={2} mb={2}>
            <Grid item xs={12} sm={4}>
              <Metric label="Sesiones" value={stats?.sesiones ?? 0} />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Metric label="Minutos" value={stats?.minutos ?? 0} />
            </Grid>
            <Grid item xs={12} sm={4}>
              <Metric label="Esfuerzo prom." value={stats?.esfuerzoPromedio ?? 0} />
            </Grid>
          </Grid>
          <Card sx={{ mb: 2 }}>
            <CardContent>
              <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
                <Typography variant="h6">
                  Grafico de progreso
                </Typography>
                <ToggleButtonGroup
                  size="small"
                  exclusive
                  value={periodo}
                  onChange={(_, value: 'weekly' | 'monthly' | null) => {
                    if (value) {
                      setPeriodo(value)
                    }
                  }}
                >
                  <ToggleButton value="weekly">Semanal</ToggleButton>
                  <ToggleButton value="monthly">Mensual</ToggleButton>
                </ToggleButtonGroup>
              </Stack>
              <ProgressChart data={stats?.puntos ?? []} />
            </CardContent>
          </Card>
          <Card>
            <CardContent>
              <Typography variant="h6" mb={2}>
                Historial
              </Typography>
              <Stack spacing={1}>
                {historial.map((item) => (
                  <Box key={item.idRegistro} sx={{ borderBottom: '1px solid', borderColor: 'divider', pb: 1 }}>
                    <Typography fontWeight={700}>{item.rutinaNombre}</Typography>
                    <Typography variant="body2" color="text.secondary">
                      {item.fecha} · {item.minutosCompletados} min · esfuerzo {item.nivelEsfuerzo}/10
                    </Typography>
                    {item.notas && <Typography variant="body2">{item.notas}</Typography>}
                  </Box>
                ))}
              </Stack>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </>
  )
}

function Metric({ label, value }: { label: string; value: number }) {
  return (
    <Card>
      <CardContent>
        <Typography variant="body2" color="text.secondary">
          {label}
        </Typography>
        <Typography variant="h4" fontWeight={700}>
          {value}
        </Typography>
      </CardContent>
    </Card>
  )
}

function ProgressChart({ data }: { data: StatsResponse['puntos'] }) {
  const width = 720
  const height = 260
  const padding = { top: 18, right: 18, bottom: 42, left: 44 }
  const plotWidth = width - padding.left - padding.right
  const plotHeight = height - padding.top - padding.bottom
  const max = Math.max(...data.map((point) => point.minutos), 1)
  const step = plotWidth / Math.max(data.length - 1, 1)
  const points = data.map((point, index) => {
    const x = padding.left + index * step
    const y = padding.top + plotHeight - (point.minutos / max) * plotHeight
    return { ...point, x, y }
  })
  const line = points.map((point) => `${point.x},${point.y}`).join(' ')
  const tickIndexes = data.length <= 8
    ? data.map((_, index) => index)
    : [0, Math.floor(data.length / 3), Math.floor((data.length * 2) / 3), data.length - 1]

  return (
    <Box sx={{ width: '100%', overflowX: 'auto' }}>
      <svg
        viewBox={`0 0 ${width} ${height}`}
        role="img"
        aria-label="Grafico de minutos completados por dia"
        style={{ width: '100%', minWidth: 520, display: 'block' }}
      >
        <line
          x1={padding.left}
          y1={padding.top + plotHeight}
          x2={width - padding.right}
          y2={padding.top + plotHeight}
          stroke="#9e9e9e"
        />
        <line
          x1={padding.left}
          y1={padding.top}
          x2={padding.left}
          y2={padding.top + plotHeight}
          stroke="#9e9e9e"
        />
        {[0, 0.5, 1].map((ratio) => {
          const y = padding.top + plotHeight - ratio * plotHeight
          return (
            <g key={ratio}>
              <line
                x1={padding.left}
                y1={y}
                x2={width - padding.right}
                y2={y}
                stroke="#eeeeee"
              />
              <text x={padding.left - 10} y={y + 4} textAnchor="end" fontSize="12" fill="#616161">
                {Math.round(max * ratio)}
              </text>
            </g>
          )
        })}
        {line && (
          <polyline
            points={line}
            fill="none"
            stroke="#00695c"
            strokeWidth="3"
            strokeLinejoin="round"
            strokeLinecap="round"
          />
        )}
        {points.map((point) => (
          <g key={point.fecha}>
            <rect
              x={point.x - Math.min(step * 0.25, 9)}
              y={point.y}
              width={Math.min(step * 0.5, 18)}
              height={padding.top + plotHeight - point.y}
              fill="#80cbc4"
              opacity="0.85"
            />
            <circle cx={point.x} cy={point.y} r="4" fill="#004d40" />
          </g>
        ))}
        {tickIndexes.map((index) => {
          const point = points[index]
          if (!point) {
            return null
          }
          return (
            <text
              key={`${point.fecha}-label`}
              x={point.x}
              y={height - 16}
              textAnchor="middle"
              fontSize="12"
              fill="#616161"
            >
              {point.fecha.slice(5)}
            </text>
          )
        })}
      </svg>
    </Box>
  )
}
