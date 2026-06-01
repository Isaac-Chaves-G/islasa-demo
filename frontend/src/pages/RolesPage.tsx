import { useCallback, useEffect, useState } from 'react'
import {
  Button,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControl,
  IconButton,
  InputLabel,
  MenuItem,
  OutlinedInput,
  Select,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Paper,
  Box,
} from '@mui/material'
import type { SelectChangeEvent } from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import EditIcon from '@mui/icons-material/Edit'
import DeleteIcon from '@mui/icons-material/Delete'
import { PageHeader } from '@/components/ui/PageHeader'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { roleService } from '@/api/roleService'
import { permisoService } from '@/api/permisoService'
import type { Permission, Role, RoleRequest } from '@/types'
import { getErrorMessage } from '@/utils/errors'

const emptyForm: RoleRequest = {
  name: '',
  description: '',
  permissionIds: [],
}

export function RolesPage() {
  const [roles, setRoles] = useState<Role[]>([])
  const [permisos, setPermisos] = useState<Permission[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [open, setOpen] = useState(false)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [form, setForm] = useState<RoleRequest>(emptyForm)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [rolesRes, permisosRes] = await Promise.all([
        roleService.getAll(),
        permisoService.getAll(),
      ])
      setRoles(rolesRes.data)
      setPermisos(permisosRes.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar roles.'))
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

  const openEdit = (role: Role) => {
    const permissionIds = permisos
      .filter((p) => role.permissions.includes(p.name))
      .map((p) => p.idPermission)
    setEditingId(role.idRole)
    setForm({
      name: role.name,
      description: role.description,
      permissionIds,
    })
    setOpen(true)
  }

  const handlePermissionChange = (event: SelectChangeEvent<number[]>) => {
    const value = event.target.value
    setForm((f) => ({
      ...f,
      permissionIds: typeof value === 'string' ? [] : value,
    }))
  }

  const handleSave = async () => {
    try {
      if (editingId) {
        await roleService.update(editingId, form)
      } else {
        await roleService.create(form)
      }
      setOpen(false)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al guardar rol.'))
    }
  }

  const handleDelete = async (id: number) => {
    if (!window.confirm('¿Eliminar este rol?')) {
      return
    }
    try {
      await roleService.remove(id)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar rol.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Roles"
        subtitle="Configuración de roles y permisos del sistema"
        action={
          <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
            Nuevo rol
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
              <TableCell>Permisos</TableCell>
              <TableCell align="right">Acciones</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {roles.map((role) => (
              <TableRow key={role.idRole} hover>
                <TableCell>{role.name}</TableCell>
                <TableCell>{role.description}</TableCell>
                <TableCell>
                  <Box display="flex" flexWrap="wrap" gap={0.5}>
                    {Array.from(role.permissions).map((p) => (
                      <Chip key={p} label={p} size="small" />
                    ))}
                  </Box>
                </TableCell>
                <TableCell align="right">
                  <IconButton color="primary" onClick={() => openEdit(role)}>
                    <EditIcon />
                  </IconButton>
                  <IconButton color="error" onClick={() => void handleDelete(role.idRole)}>
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>{editingId ? 'Editar rol' : 'Nuevo rol'}</DialogTitle>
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
            <FormControl fullWidth>
              <InputLabel>Permisos</InputLabel>
              <Select
                multiple
                value={form.permissionIds}
                onChange={handlePermissionChange}
                input={<OutlinedInput label="Permisos" />}
                renderValue={(selected) =>
                  selected
                    .map((id) => permisos.find((p) => p.idPermission === id)?.name ?? id)
                    .join(', ')
                }
              >
                {permisos.map((p) => (
                  <MenuItem key={p.idPermission} value={p.idPermission}>
                    {p.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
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
