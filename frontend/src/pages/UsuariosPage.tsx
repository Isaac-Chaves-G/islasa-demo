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
  MenuItem,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import EditIcon from '@mui/icons-material/Edit'
import DeleteIcon from '@mui/icons-material/Delete'
import { PageHeader } from '@/components/ui/PageHeader'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { AlertMessage } from '@/components/ui/AlertMessage'
import { usuarioService } from '@/api/usuarioService'
import { roleService } from '@/api/roleService'
import type { Role, Usuario, UsuarioRequest } from '@/types'
import { useAppSelector } from '@/hooks/useAppDispatch'
import { hasPermission } from '@/utils/auth'
import { getErrorMessage } from '@/utils/errors'

const emptyForm: UsuarioRequest = {
  nombre: '',
  apellido: '',
  email: '',
  password: '',
  roleId: 0,
}

export function UsuariosPage() {
  const permissions = useAppSelector((state) => state.auth.permissions)
  const canWrite = hasPermission(permissions, ['WRITE_USERS', 'MANAGE_ROLES'])
  const canDelete = hasPermission(permissions, ['DELETE_USERS', 'MANAGE_ROLES'])

  const [usuarios, setUsuarios] = useState<Usuario[]>([])
  const [roles, setRoles] = useState<Role[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [open, setOpen] = useState(false)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [form, setForm] = useState<UsuarioRequest>(emptyForm)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [usuariosRes, rolesRes] = await Promise.all([
        usuarioService.getAll(),
        canWrite ? roleService.getAll() : Promise.resolve({ data: [] as Role[] }),
      ])
      setUsuarios(usuariosRes.data)
      setRoles(rolesRes.data)
    } catch (err) {
      setError(getErrorMessage(err, 'Error al cargar usuarios.'))
    } finally {
      setLoading(false)
    }
  }, [canWrite])

  useEffect(() => {
    void loadData()
  }, [loadData])

  const openCreate = () => {
    setEditingId(null)
    setForm({ ...emptyForm, roleId: roles[0]?.idRole ?? 3 })
    setOpen(true)
  }

  const openEdit = (usuario: Usuario) => {
    const role = roles.find((r) => r.name === usuario.roleName)
    setEditingId(usuario.idUsuario)
    setForm({
      nombre: usuario.nombre,
      apellido: usuario.apellido,
      email: usuario.email,
      password: '',
      roleId: role?.idRole ?? 3,
    })
    setOpen(true)
  }

  const handleSave = async () => {
    try {
      if (editingId) {
        await usuarioService.update(editingId, form)
      } else {
        await usuarioService.create(form)
      }
      setOpen(false)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al guardar usuario.'))
    }
  }

  const handleDelete = async (id: number) => {
    if (!window.confirm('¿Eliminar este usuario?')) {
      return
    }
    try {
      await usuarioService.remove(id)
      await loadData()
    } catch (err) {
      setError(getErrorMessage(err, 'Error al eliminar usuario.'))
    }
  }

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Usuarios"
        subtitle="Administración de cuentas de la comunidad universitaria"
        action={
          canWrite ? (
            <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
              Nuevo usuario
            </Button>
          ) : undefined
        }
      />
      <AlertMessage message={error} onClose={() => setError(null)} />

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Nombre</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Rol</TableCell>
              <TableCell>Registro</TableCell>
              {(canWrite || canDelete) && <TableCell align="right">Acciones</TableCell>}
            </TableRow>
          </TableHead>
          <TableBody>
            {usuarios.map((u) => (
              <TableRow key={u.idUsuario} hover>
                <TableCell>
                  {u.nombre} {u.apellido}
                </TableCell>
                <TableCell>{u.email}</TableCell>
                <TableCell>{u.roleName}</TableCell>
                <TableCell>{u.fechaRegistro}</TableCell>
                {(canWrite || canDelete) && (
                  <TableCell align="right">
                    {canWrite && (
                      <IconButton color="primary" onClick={() => openEdit(u)}>
                        <EditIcon />
                      </IconButton>
                    )}
                    {canDelete && (
                      <IconButton color="error" onClick={() => void handleDelete(u.idUsuario)}>
                        <DeleteIcon />
                      </IconButton>
                    )}
                  </TableCell>
                )}
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)} fullWidth maxWidth="sm">
        <DialogTitle>{editingId ? 'Editar usuario' : 'Nuevo usuario'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} mt={1}>
            <TextField
              label="Nombre"
              value={form.nombre}
              onChange={(e) => setForm((f) => ({ ...f, nombre: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Apellido"
              value={form.apellido}
              onChange={(e) => setForm((f) => ({ ...f, apellido: e.target.value }))}
              fullWidth
            />
            <TextField
              label="Email"
              value={form.email}
              onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))}
              fullWidth
            />
            <TextField
              label={editingId ? 'Contraseña (vacío = no cambiar)' : 'Contraseña'}
              type="password"
              value={form.password}
              onChange={(e) => setForm((f) => ({ ...f, password: e.target.value }))}
              fullWidth
            />
            <TextField
              select
              label="Rol"
              value={form.roleId}
              onChange={(e) =>
                setForm((f) => ({ ...f, roleId: Number(e.target.value) }))
              }
              fullWidth
            >
              {roles.map((r) => (
                <MenuItem key={r.idRole} value={r.idRole}>
                  {r.name}
                </MenuItem>
              ))}
            </TextField>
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
