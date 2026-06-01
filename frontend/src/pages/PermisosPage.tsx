import { useCallback, useEffect, useState } from 'react'
import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Paper,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import EditIcon from '@mui/icons-material/Edit'
import DeleteIcon from '@mui/icons-material/Delete'
import { PageHeader } from '@/components/ui/PageHeader'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { permisoService } from '@/api/permisoService'
import type { Permission, PermissionRequest } from '@/types'
import { getErrorMessage } from '@/utils/errors'

const emptyForm: PermissionRequest = { name: '', description: '' }

export function PermisosPage() {
  const [permisos, setPermisos] = useState<Permission[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [open, setOpen] = useState(false)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [form, setForm] = useState<PermissionRequest>(emptyForm)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const { data } = await permisoService.getAll()
      setPermisos(data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar permisos.'))
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const openCreate = () => {
    setEditingId(null)
    setForm(emptyForm)
    setOpen(true)
  }

  const openEdit = (permiso: Permission) => {
    setEditingId(permiso.idPermission)
    setForm({ name: permiso.name, description: permiso.description })
    setOpen(true)
  }

  const handleSave = async () => {
    try {
      if (editingId) {
        await permisoService.update(editingId, form)
      } else {
        await permisoService.create(form)
      }
      setOpen(false)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al guardar permiso.'))
    }
  }

  const handleDelete = async (id: number) => {
    if (!window.confirm('¿Eliminar este permiso?')) {
      return
    }
    try {
      await permisoService.remove(id)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar permiso.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Permisos"
        subtitle="Catálogo de permisos del sistema"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
            Nuevo permiso
          </Button>
        }
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Nombre</TableCell>
              <TableCell>Descripción</TableCell>
              <TableCell align="right">Acciones</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {permisos.map((p) => (
              <TableRow key={p.idPermission} hover>
                <TableCell>{p.name}</TableCell>
                <TableCell>{p.description}</TableCell>
                <TableCell align="right">
                  <IconButton color="primary" onClick={() => openEdit(p)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton color="error" onClick={() => void handleDelete(p.idPermission)}>
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>{editingId ? 'Editar permiso' : 'Nuevo permiso'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} mt={1}>
            <TextField
              label="Nombre"
              value={form.name}
              onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Descripción"
              value={form.description}
              onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
              fullWidth
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancelar</Button>
          <Button variant="contained" onClick={() => void handleSave()}>
            Guardar
          </Button>
        </DialogActions>
      </Dialog>
    </>
  )
}
