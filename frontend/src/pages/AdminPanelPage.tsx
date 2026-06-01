import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Button,
  Card,
  CardContent,
  Grid,
  IconButton,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import AssignmentIndIcon from '@mui/icons-material/AssignmentInd'
import DeleteIcon from '@mui/icons-material/Delete'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { PageHeader } from '@/components/ui/PageHeader'
import { fitnessService } from '@/api/fitnessService'
import { usuarioService } from '@/api/usuarioService'
import type { Usuario, UsuarioAsignado } from '@/types'
import { getErrorMessage } from '@/utils/errors'

export function AdminPanelPage() {
  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [asignaciones, setAsignaciones] = useState<UsuarioAsignado[]>([])
  const [idEntrenador, setIdEntrenador] = useState(0)
  const [idUsuario, setIdUsuario] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [usuariosRes, asignadosRes] = await Promise.all([
        usuarioService.getAll(),
        fitnessService.asignados(),
      ])
      setUsuarios(usuariosRes.data)
      setAsignaciones(asignadosRes.data)
      const firstTrainer = usuariosRes.data.find((usuario) => usuario.roleName === 'ENTRENADOR')
      const firstUser = usuariosRes.data.find((usuario) => usuario.roleName === 'USUARIO')
      setIdEntrenador((current) => current || firstTrainer?.idUsuario || 0)
      setIdUsuario((current) => current || firstUser?.idUsuario || 0)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar panel administrativo.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const trainers = useMemo(
    () => usuarios.filter((usuario) => usuario.roleName === 'ENTRENADOR'),
    [usuarios],
  )
  const regularUsers = useMemo(
    () => usuarios.filter((usuario) => usuario.roleName === 'USUARIO'),
    [usuarios],
  )

  const assign = async () => {
    try {
      await fitnessService.asignarEntrenador(idEntrenador, idUsuario)
      setSuccess('Asignacion creada correctamente.')
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al crear asignacion.'))
    }
  }

  const removeAssignment = async (asignacion: UsuarioAsignado) => {
    if (!window.confirm(`Eliminar asignacion de ${asignacion.nombre} ${asignacion.apellido}?`)) {
      return
    }
    try {
      await fitnessService.eliminarAsignacion(asignacion.idAsignacion)
      setSuccess('Asignacion eliminada correctamente.')
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar asignacion.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Panel administrativo"
        subtitle="Gestion central de entrenadores, usuarios, ejercicios, eventos y asignaciones"
      />
      <AlertMessage message={error} onClose={() => setError(null)} />
      <AlertMessage severity="success" message={success} onClose={() => setSuccess(null)} />

      <Grid container spacing={3}>
        <Grid item xs={12} md={4}>
          <Metric title="Usuarios" value={usuarios.length} />
        </Grid>
        <Grid item xs={12} md={4}>
          <Metric title="Entrenadores" value={trainers.length} />
        </Grid>
        <Grid item xs={12} md={4}>
          <Metric title="Asignaciones" value={asignaciones.length} />
        </Grid>

        <Grid item xs={12} md={5}>
          <Card>
            <CardContent>
              <Stack spacing={2}>
                <Typography variant="h6">Asignar entrenador</Typography>
                <TextField
                  select
                  label="Entrenador"
                  value={idEntrenador}
                  onChange={(e) => setIdEntrenador(Number(e.target.value))}
                  fullWidth
                >
                  {trainers.map((usuario) => (
                    <MenuItem key={usuario.idUsuario} value={usuario.idUsuario}>
                      {usuario.nombre} {usuario.apellido}
                    </MenuItem>
                  ))}
                </TextField>
                <TextField
                  select
                  label="Usuario"
                  value={idUsuario}
                  onChange={(e) => setIdUsuario(Number(e.target.value))}
                  fullWidth
                >
                  {regularUsers.map((usuario) => (
                    <MenuItem key={usuario.idUsuario} value={usuario.idUsuario}>
                      {usuario.nombre} {usuario.apellido}
                    </MenuItem>
                  ))}
                </TextField>
                <Button
                  variant="contained"
                  startIcon={<AssignmentIndIcon />}
                  disabled={!idEntrenador || !idUsuario}
                  onClick={() => void assign()}
                >
                  Asignar
                </Button>
              </Stack>
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={7}>
          <Card>
            <CardContent>
              <Typography variant="h6" mb={2}>
                Asignaciones activas
              </Typography>
              <Stack spacing={1}>
                {asignaciones.map((asignacion) => (
                  <Stack
                    key={asignacion.idAsignacion}
                    direction="row"
                    justifyContent="space-between"
                    alignItems="center"
                    spacing={1}
                  >
                    <Typography variant="body2">
                      {asignacion.nombre} {asignacion.apellido} · {asignacion.entrenadorNombre}
                    </Typography>
                    <IconButton
                      aria-label="eliminar asignacion"
                      color="error"
                      onClick={() => void removeAssignment(asignacion)}
                    >
                      <DeleteIcon />
                    </IconButton>
                  </Stack>
                ))}
              </Stack>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </>
  )
}

function Metric({ title, value }: { title: string; value: number }) {
  return (
    <Card>
      <CardContent>
        <Typography variant="body2" color="text.secondary">
          {title}
        </Typography>
        <Typography variant="h4" fontWeight={700}>
          {value}
        </Typography>
      </CardContent>
    </Card>
  )
}
